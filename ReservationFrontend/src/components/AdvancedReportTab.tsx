import React, { useState, useMemo } from 'react';
import { Row, Col, Form, Table } from 'react-bootstrap';
import { AnalyticsReporting } from '../utils/interfaces';
import { Line, Bar } from 'react-chartjs-2';

import {
    Chart as ChartJS,
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    BarElement,
    Title,
    Tooltip,
    Legend,
} from 'chart.js';

ChartJS.register(
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    BarElement,
    Title,
    Tooltip,
    Legend
);

const StatCard: React.FC<{ title: string; value: string | number }> = ({ title, value }) => (
    <div className="stat-card">
        <div className="stat-card-title">{title}</div>
        <div className="stat-card-value">{value}</div>
    </div>
);

const toLocalDate = (datetime: string) => datetime.split('T')[0];

interface AdvancedReportTabProps {
    reservations: AnalyticsReporting[];
}

const AdvancedReportTab: React.FC<AdvancedReportTabProps> = ({ reservations }) => {

    const [filterBrand, setFilterBrand] = useState('');
    const [filterSegment, setFilterSegment] = useState('');

    const filteredData = useMemo(() => {
        return reservations.filter(res => {
            const brandMatch = filterBrand ? res.brand.toLowerCase().includes(filterBrand.toLowerCase()) : true;
            const segmentMatch = filterSegment ? res.segment.toLowerCase().includes(filterSegment.toLowerCase()) : true;
            return brandMatch && segmentMatch;
        });
    }, [reservations, filterBrand, filterSegment]);

    const kpis = useMemo(() => {
        const totalRevenue = filteredData.reduce((sum, res) => sum + res.price, 0);
        const totalKmDriven = filteredData.reduce((sum, res) => sum + (res.kmDriven || 0), 0);
        return {
            totalReservations: filteredData.length,
            totalRevenue: totalRevenue,
            avgRevenue: filteredData.length > 0 ? (totalRevenue / filteredData.length) : 0,
            totalKmDriven: totalKmDriven,
        };
    }, [filteredData]);

    const lineChartData = useMemo(() => {
        const revenueByDay: Record<string, number> = {};
        filteredData.forEach(res => {
            const day = toLocalDate(res.startDate);
            revenueByDay[day] = (revenueByDay[day] || 0) + res.price;
        });
        const sortedDays = Object.keys(revenueByDay).sort();
        return {
            labels: sortedDays,
            datasets: [{
                label: 'Revenue',
                data: sortedDays.map(day => revenueByDay[day]),
                borderColor: 'rgb(13, 110, 253)',
                backgroundColor: 'rgba(13, 110, 253, 0.5)',
                fill: true,
                tension: 0.1
            }]
        };
    }, [filteredData]);

    const vehicleUsageData = useMemo(() => {
        const kmByVin: Record<string, number> = {};
        filteredData.forEach(res => {
            kmByVin[res.vin] = (kmByVin[res.vin] || 0) + (res.kmDriven || 0);
        });
        const sortedVins = Object.entries(kmByVin).sort((a, b) => b[1] - a[1]).slice(0, 10);
        return {
            labels: sortedVins.map(entry => entry[0]),
            datasets: [{
                label: 'Total Km Driven',
                data: sortedVins.map(entry => entry[1]),
                backgroundColor: 'rgba(25, 135, 84, 0.7)',
            }]
        };
    }, [filteredData]);

    const customerRevenueData = useMemo(() => {
        const revenueByUser: Record<string, number> = {};
        filteredData.forEach(res => {
            revenueByUser[res.userId] = (revenueByUser[res.userId] || 0) + res.price;
        });
        const sortedUsers = Object.entries(revenueByUser).sort((a, b) => b[1] - a[1]).slice(0, 10);
        return {
            labels: sortedUsers.map(entry => `...${entry[0].slice(-6)}`),
            datasets: [{
                label: 'Total Revenue',
                data: sortedUsers.map(entry => entry[1]),
                backgroundColor: 'rgba(220, 53, 69, 0.7)',
            }]
        };
    }, [filteredData]);

    const lineChartOptions = {
        responsive: true,
        plugins: { legend: { position: 'top' as const }, title: { display: true, text: 'Revenue Over Time' } },
    };
    const barChartOptions = (title: string) => ({
        responsive: true,
        plugins: { legend: { display: false }, title: { display: true, text: title } },
    });

    if (reservations.length === 0) {
        return (
            <div className="dashboard-card" style={{ padding: '2rem', textAlign: 'center' }}>
                <p className="lead" style={{color: '#6c757d'}}>No advanced report data found for the selected period.</p>
            </div>
        );
    }

    return (
        <div>

            <div className="stat-card-row">
                <StatCard title="Total Revenue" value={`€ ${kpis.totalRevenue.toFixed(2)}`} />
                <StatCard title="Total Reservations" value={kpis.totalReservations} />
                <StatCard title="Avg. Revenue / Reservation" value={`€ ${kpis.avgRevenue.toFixed(2)}`} />
                <StatCard title="Total Km Driven" value={`${kpis.totalKmDriven.toLocaleString()} km`} />
            </div>

            <div className="dashboard-card" style={{ padding: '1rem', marginBottom: '2rem'}}>
                <Line options={lineChartOptions} data={lineChartData} />
            </div>

            <Row>
                <Col md={12} className="mb-4">
                    <div className="dashboard-card h-100" style={{ padding: '1rem' }}>
                        <Bar options={barChartOptions('Top 15 Vehicles (by Km Driven)')} data={vehicleUsageData} />
                    </div>
                </Col>
                <Col md={12} className="mb-4">
                    <div className="dashboard-card h-100" style={{ padding: '1rem' }}>
                        <Bar options={barChartOptions('Top 10 Customers (by Revenue)')} data={customerRevenueData} />
                    </div>
                </Col>
            </Row>

            <div>
                <h2 style={{ textAlign: 'left', marginBottom: '1.5rem' }}>Detailed Reservation Report</h2>
                <Row className="mb-3">
                    <Col md={4}>
                        <Form.Control type="text" placeholder="Filter by brand" value={filterBrand} onChange={(e) => setFilterBrand(e.target.value)} />
                    </Col>
                    <Col md={4}>
                        <Form.Control type="text" placeholder="Filter by segment" value={filterSegment} onChange={(e) => setFilterSegment(e.target.value)} />
                    </Col>
                </Row>

                <div className="table-wrapper">
                    <Table responsive hover className="reservation-table">
                        <thead>
                        <tr>
                            <th>Res. ID</th>
                            <th>Status</th>
                            <th>Brand</th>
                            <th>Model</th>
                            <th>Segment</th>
                            <th>Km Driven</th>
                            <th>Start Date</th>
                            <th>End Date</th>
                            <th>Price</th>
                        </tr>
                        </thead>
                        <tbody>
                        {filteredData.length > 0 ? (
                            filteredData.map((res) => (
                                <tr key={res.id}>
                                    <td><strong>{res.reservationId}</strong></td>
                                    <td>{res.status}</td>
                                    <td>{res.brand}</td>
                                    <td>{res.carModel}</td>
                                    <td>{res.segment}</td>
                                    <td>{res.kmDriven || 0} km</td>
                                    <td>{new Date(res.startDate).toLocaleString()}</td>
                                    <td>{new Date(res.endDate).toLocaleString()}</td>
                                    <td>€{res.price.toFixed(2)}</td>
                                </tr>
                            ))
                        ) : (
                            <tr>
                                <td colSpan={9} className="document-list-empty">
                                    No data matches your filters.
                                </td>
                            </tr>
                        )}
                        </tbody>
                    </Table>
                </div>
            </div>
        </div>
    );
};

export default AdvancedReportTab;