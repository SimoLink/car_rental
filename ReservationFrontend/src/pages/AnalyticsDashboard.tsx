import React, { useState, useEffect, useMemo } from 'react';
import { Row, Col, Form, Button, Spinner, Alert, Table, Tabs, Tab } from 'react-bootstrap';
import { toast } from 'react-toastify';
import API from '../service/API';
import { StatisticsDTO, UsageDTO, AnalyticsReporting } from '../utils/interfaces';

import {
    Chart as ChartJS,
    CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend, ArcElement,
} from 'chart.js';
import { Bar, Pie } from 'react-chartjs-2';

import '../style/list.css';
import '../style/form.css';
import '../style/analytics.css';
import AdvancedReportTab from '../components/AdvancedReportTab';

ChartJS.register(
    CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend, ArcElement
);

const CHART_COLORS_ALPHA = [
    'rgba(13, 110, 253, 0.7)',
    'rgba(25, 135, 84, 0.7)',
    'rgba(255, 193, 7, 0.7)',
    'rgba(220, 53, 69, 0.7)',
    'rgba(13, 202, 240, 0.7)',
    'rgba(108, 117, 125, 0.7)',
    'rgba(244, 124, 40, 0.7)',
    'rgba(100, 40, 244, 0.7)',
];

const formatDateForInput = (date: Date): string => {
    const userOffset = date.getTimezoneOffset() * 60000;
    const localDate = new Date(date.getTime() - userOffset);
    return localDate.toISOString().slice(0, 16);
};

const getDefaultDates = () => {
    const now = new Date();
    const year = now.getFullYear();
    const month = now.getMonth();

    const startOfMonth = new Date(year, month, 1, 0, 0, 0);
    const endOfMonth = new Date(year, month + 1, 0, 23, 59, 59);

    return {
        defaultStart: formatDateForInput(startOfMonth),
        defaultEnd: formatDateForInput(endOfMonth),
    };
};

const toLocalDate = (datetime: string) => datetime.split('T')[0];

const AnalyticsDashboard: React.FC = () => {
    const { defaultStart, defaultEnd } = getDefaultDates();
    const [startDate, setStartDate] = useState(defaultStart);
    const [endDate, setEndDate] = useState(defaultEnd);

    const [statistics, setStatistics] = useState<Record<string, StatisticsDTO[]> | null>(null);
    const [vehicleUsage, setVehicleUsage] = useState<Record<string, UsageDTO> | null>(null);
    const [reservations, setReservations] = useState<AnalyticsReporting[]>([]);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [activeTab, setActiveTab] = useState('overview');

    const [showUnusedVehicles, setShowUnusedVehicles] = useState(false);

    const handleLoadData = async () => {
        if (!startDate || !endDate) {
            toast.warn("Please select both a start and end date.");
            return;
        }
        setLoading(true);
        setError(null);
        setStatistics(null);
        setVehicleUsage(null);
        setReservations([]);

        try {
            const results = await Promise.allSettled([
                API.getStatistics(startDate, endDate),
                API.getVehicleUsage(startDate, endDate),
                API.getAnalyticsReservations(
                    null, null, null, null,
                    toLocalDate(startDate),
                    toLocalDate(endDate)
                )
            ]);

            let dataFound = false;
            let hadError = false;

            if (results[0].status === 'fulfilled') {
                setStatistics(results[0].value);
                if (Object.keys(results[0].value).length > 0) dataFound = true;
            } else {
                setError(prev => (prev || '') + 'Failed to load statistics. ');
                hadError = true;
            }

            if (results[1].status === 'fulfilled') {
                setVehicleUsage(results[1].value);
                if (Object.keys(results[1].value).length > 0) dataFound = true;
            } else {
                setError(prev => (prev || '') + 'Failed to load vehicle usage. ');
                hadError = true;
            }

            if (results[2].status === 'fulfilled') {
                setReservations(results[2].value);
                if (results[2].value.length > 0) dataFound = true;
            } else {
                const err: any = results[2].reason;
                let errorMsg = err.message || "Failed to fetch reservations report.";
                if (err.status === 403) errorMsg = "Check permissions for Advanced Report (403).";
                setError(prev => (prev || '') + errorMsg);
                hadError = true;
            }

            if (!dataFound && !hadError) {
                toast.info("No data found for the selected period.");
            }
            if (hadError) {
                toast.error("Some data failed to load. Check errors.");
            }

        } catch (err: any) {
            const errorMsg = err.message || "An unexpected error occurred.";
            setError(errorMsg);
            toast.error(errorMsg);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        void handleLoadData();
    }, []);

    const filteredVehicleUsageEntries = useMemo(() => {
        if (!vehicleUsage) return [];
        const entries = Object.entries(vehicleUsage);
        if (showUnusedVehicles) {
            return entries;
        }
        return entries.filter(([, usage]) => usage.totalReservation > 0);
    }, [vehicleUsage, showUnusedVehicles]);


    const renderOverviewContent = () => {

        const getChartData = (dataKey: string, valueKey: 'firstValue' | 'secondValue') => {
            if (!statistics || !statistics[dataKey]) return { labels: [], datasets: [] };

            const labels = statistics[dataKey].map(item => item.description);
            const data = statistics[dataKey].map(item => item[valueKey]);

            const backgroundColors = labels.map((_, i) => CHART_COLORS_ALPHA[i % CHART_COLORS_ALPHA.length]);
            const borderColors = backgroundColors.map(color => color.replace('0.7', '1'));

            return {
                labels,
                datasets: [{
                    label: dataKey,
                    data,
                    backgroundColor: backgroundColors,
                    borderColor: borderColors,
                    borderWidth: 1
                }],
            };
        };

        const pieOptions = (title: string) => ({
            responsive: true,
            plugins: { legend: { position: 'top' as const }, title: { display: true, text: title } },
        });

        const barOptions = (title: string) => ({
            responsive: true,
            plugins: { legend: { display: false }, title: { display: true, text: title } },
        });

        return (
            <>
                {statistics && (
                    <div className="mb-5">
                        <h2 style={{ textAlign: 'left', marginBottom: '1.5rem' }}>Reservation Statistics</h2>
                        <Row>
                            <Col md={6} lg={4} className="mb-4">
                                <div className="dashboard-card h-100" style={{ padding: '1rem' }}>
                                    {statistics.engineType ? (
                                        <Pie
                                            options={pieOptions('Rentals by Engine Type (%)')}
                                            data={getChartData('engineType', 'firstValue')}
                                        />
                                    ) : <p>No Engine Type Data</p>}
                                </div>
                            </Col>
                            <Col md={6} lg={4} className="mb-4">
                                <div className="dashboard-card h-100" style={{ padding: '1rem' }}>
                                    {statistics.segment ? (
                                        <Pie options={pieOptions('Reservations by Segment (%)')} data={getChartData('segment', 'firstValue')} />
                                    ) : <p>No Segment Data</p>}
                                </div>
                            </Col>
                            <Col md={6} lg={4} className="mb-4">
                                <div className="dashboard-card" style={{ padding: '1rem', height: '450px' }}>
                                    {statistics.brand ? (
                                        <Bar
                                            options={{
                                                ...barOptions('Reservations by Brand (Count)'),
                                                maintainAspectRatio: false,
                                            }}
                                            data={getChartData('brand', 'secondValue')}
                                        />
                                    ) : (
                                        <p>No Brand Data</p>
                                    )}
                                </div>
                            </Col>

                        </Row>
                    </div>
                )}

                {vehicleUsage && (
                    <div>
                        <div className="d-flex justify-content-between align-items-center mb-3">
                            <h2 style={{ textAlign: 'left', marginBottom: 0 }}>Vehicle Usage Report</h2>
                            <Form.Check
                                type="switch"
                                id="unused-vehicle-switch"
                                label="Show unused vehicles"
                                checked={showUnusedVehicles}
                                onChange={(e) => setShowUnusedVehicles(e.target.checked)}
                            />
                        </div>

                        <div className="table-wrapper">
                            <Table responsive hover className="reservation-table">
                                <thead>
                                <tr>
                                    <th>VIN</th>
                                    <th>Brand</th>
                                    <th>Model</th>
                                    <th>Segment</th>
                                    <th>Km Driven</th>
                                    <th>Hours in Use</th>
                                    <th>Total Reservations</th>
                                </tr>
                                </thead>
                                <tbody>
                                {filteredVehicleUsageEntries.length > 0 ? (
                                    filteredVehicleUsageEntries.map(([vin, usage]) => (
                                        <tr key={vin}>
                                            <td><strong>{vin}</strong></td>
                                            <td>{usage.brand}</td>
                                            <td>{usage.carModel}</td>
                                            <td>{usage.segment}</td>
                                            <td>{usage.kmDriven.toLocaleString()} km</td>
                                            <td>{usage.hours.startsWith("-") ? "Error" : usage.hours.replace('PT', '').replace('H', 'h ')}</td>
                                            <td>{usage.totalReservation}</td>
                                        </tr>
                                    ))
                                ) : (
                                    <tr>
                                        <td colSpan={7} className="document-list-empty">
                                            {Object.keys(vehicleUsage).length > 0 ?
                                                'No vehicles with reservations in this period. (Try enabling "Show unused vehicles")' :
                                                'No vehicle usage data found for this period.'
                                            }
                                        </td>
                                    </tr>
                                )}
                                </tbody>
                            </Table>
                        </div>
                    </div>
                )}
            </>
        );
    };

    return (
        <div className="layout-container">
            <div className="layout-container-title">
                <h1>Analytics Dashboard</h1>
            </div>

            <div className="form-container" style={{ maxWidth: '100%', padding: '30px', marginBottom: '1rem' }}>
                <Row className="align-items-end" as="form" onSubmit={(e) => { e.preventDefault(); void handleLoadData(); }}>
                    <Col md={5}>
                        <Form.Group className="form-group" controlId="startDate">
                            <Form.Label className="form-label">Start Date</Form.Label>
                            <Form.Control
                                className="form-control"
                                type="datetime-local"
                                value={startDate}
                                onChange={(e) => setStartDate(e.target.value)}
                                required
                            />
                        </Form.Group>
                    </Col>
                    <Col md={5}>
                        <Form.Group className="form-group" controlId="endDate">
                            <Form.Label className="form-label">End Date</Form.Label>
                            <Form.Control
                                className="form-control"
                                type="datetime-local"
                                value={endDate}
                                onChange={(e) => setEndDate(e.target.value)}
                                required
                            />
                        </Form.Group>
                    </Col>
                    <Col md={2}>
                        <Form.Group className="form-group">
                            <Button className="view-button" type="submit" disabled={loading} style={{width: '100%'}}>
                                {loading ? <Spinner as="span" animation="border" size="sm" /> : 'Load Data'}
                            </Button>
                        </Form.Group>
                    </Col>
                </Row>
            </div>

            {loading && (
                <div className="text-center my-4">
                    <Spinner animation="border" role="status">
                        <span className="visually-hidden">Loading...</span>
                    </Spinner>
                </div>
            )}

            {error && <Alert variant="danger">Error(s): {error}</Alert>}

            <Tabs
                activeKey={activeTab}
                onSelect={(k) => setActiveTab(k as string)}
                className="mb-3"
                fill
            >
                <Tab eventKey="overview" title="📈 Overview">
                    {!loading && activeTab === 'overview' && renderOverviewContent()}
                </Tab>

                <Tab eventKey="advanced" title="📊 Advanced Report">
                    {!loading && activeTab === 'advanced' && (
                        <AdvancedReportTab reservations={reservations} />
                    )}
                </Tab>
            </Tabs>
        </div>
    );
};

export default AnalyticsDashboard;