import React, { useState, useEffect } from 'react';
import { MapContainer, TileLayer, Marker, Popup, Polyline } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import { LatLngExpression } from 'leaflet';
import { Button, Form, Row, Col, Spinner, InputGroup, Modal, Table } from 'react-bootstrap';
import { toast } from 'react-toastify';
import API from '../service/API';
import { Coordinate, VehicleInt } from '../utils/interfaces';

import '../style/list.css';
import '../style/form.css';

import MapUpdater from '../components/MapUpdater';

import L from 'leaflet';
import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';

const DefaultIcon = L.icon({
    iconUrl: icon,
    shadowUrl: iconShadow,
    iconAnchor: [12, 41]
});
L.Marker.prototype.options.icon = DefaultIcon;

const VehicleTrackingDashboard: React.FC = () => {
    const [coordinates, setCoordinates] = useState<Coordinate[]>([]);
    const [loading, setLoading] = useState(true);
    const [mapCenter, setMapCenter] = useState<LatLngExpression>([45.0703, 7.6869]);
    const [mapZoom, ] = useState(12);

    const [showAllCoords, setShowAllCoords] = useState(false);
    const [reservationIdInput, setReservationIdInput] = useState('');

    const [path, setPath] = useState<LatLngExpression[]>([]);

    const [vehicleId, setVehicleId] = useState<number | null>(null);
    const [selectedVehicleIdentifier, setSelectedVehicleIdentifier] = useState('');
    const [showVehicleModal, setShowVehicleModal] = useState(false);
    const [allVehicles, setAllVehicles] = useState<VehicleInt[]>([]);
    const [vehicleSearch, setVehicleSearch] = useState('');

    const fetchLatestForAllVehicles = async () => {
        setLoading(true);
        setPath([]);
        try {
            const data = await API.getLatestCoordinatesForAllVehicles();
            setCoordinates(data);
            if (data.length > 0 && data[0].latitude && data[0].longitude) {
                setMapCenter([data[0].latitude, data[0].longitude]);
            } else {
                setMapCenter([45.0703, 7.6869]);
            }
        } catch (error) {
            toast.error("Failed to load vehicle locations.");
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        void fetchLatestForAllVehicles();
    }, []);

    const openVehicleModal = async () => {
        try {
            const vehicles = await API.getAllVehicles(0, 100, null, '', '', 'licensePlate', 'ASC');
            if (vehicles) {
                setAllVehicles(vehicles);
            } else {
                setAllVehicles([]);
            }
            setShowVehicleModal(true);
        } catch (error) {
            console.error("Failed to load vehicles:", error);
            toast.error("Failed to load vehicle list.");
        }
    };

    const handleVehicleSearch = async () => {
        if (vehicleId === null) {
            toast.warn("Please select a Vehicle.");
            return;
        }
        setLoading(true);
        setReservationIdInput('');

        try {
            if (showAllCoords) {
                const data = await API.getAllCoordinatesByVehicle(vehicleId);
                const allCoords = Object.values(data).flat();
                setCoordinates(allCoords);
                if (allCoords.length > 0) {
                    const positions = allCoords
                        .filter(c => c.latitude != null && c.longitude != null)
                        .map(c => [c.latitude!, c.longitude!] as LatLngExpression);
                    setPath(positions);
                    if(positions[0]) setMapCenter(positions[0]);
                } else {
                    toast.info("No tracking history found for this vehicle.");
                    setPath([]);
                }
            } else {
                setPath([]);
                const data = await API.getLatestCoordinateForVehicle(vehicleId);
                if (data && data.latitude && data.longitude) {
                    setCoordinates([data]);
                    setMapCenter([data.latitude, data.longitude]);
                } else {
                    setCoordinates([]);
                    toast.info("No recent location found for this vehicle.");
                }
            }
        } catch (error) {
            toast.error("Error fetching vehicle data.");
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    const handleReservationSearch = async () => {
        const reservationId = parseInt(reservationIdInput, 10);
        if (isNaN(reservationId)) {
            toast.warn("Please enter a valid Reservation ID.");
            return;
        }
        setLoading(true);
        setVehicleId(null);
        setSelectedVehicleIdentifier('');

        try {
            const data = await API.getAllCoordinatesByReservation(reservationId);
            setCoordinates(data);
            if (data.length > 0) {
                const positions = data
                    .filter(c => c.latitude != null && c.longitude != null)
                    .map(c => [c.latitude!, c.longitude!] as LatLngExpression);
                setPath(positions);
                if(positions[0]) setMapCenter(positions[0]);
            } else {
                toast.info("No tracking data found for this reservation.");
                setPath([]);
            }
        } catch (error) {
            toast.error("Error fetching reservation data.");
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    const handleClearVehicle = () => {
        setVehicleId(null);
        setSelectedVehicleIdentifier('');
    };

    const handleReset = () => {
        setVehicleId(null);
        setSelectedVehicleIdentifier('');
        setReservationIdInput('');
        setShowAllCoords(false);
        void fetchLatestForAllVehicles();
    }

    return (
        <div className="layout-container">
            <div className="layout-container-title">
                <h1>Vehicle Tracking Dashboard</h1>
                <Button className="filter-button" onClick={handleReset}>Reset View</Button>
            </div>

            <div className="tracking-controls-container">
                <Row className="w-100 justify-content-center">

                    <Col md={5}>
                        <Form.Group>
                            <Form.Label className="form-label">Search by Vehicle</Form.Label>

                            <InputGroup>
                                <Form.Control
                                    type="text"
                                    placeholder="Select a vehicle"
                                    value={selectedVehicleIdentifier}
                                    readOnly
                                    onClick={vehicleId === null ? openVehicleModal : undefined}
                                    style={vehicleId === null ? { cursor: 'pointer' } : { cursor: 'default' }}
                                />

                                {vehicleId === null ? (
                                    <Button variant="success" onClick={openVehicleModal}
                                            style={{
                                                backgroundColor: '#198754',
                                                borderColor: '#198754',
                                                color: 'white'
                                            }}
                                    >
                                        Select
                                    </Button>
                                ) : (
                                    <Button
                                        variant="primary"
                                        onClick={handleVehicleSearch}
                                    >
                                        Search
                                    </Button>
                                )}
                            </InputGroup>

                            <div className="d-flex justify-content-between align-items-center mt-2">
                                <Form.Check
                                    type="switch"
                                    id="all-coords-switch"
                                    label="Show full history"
                                    className="mb-0"
                                    checked={showAllCoords}
                                    onChange={(e) => setShowAllCoords(e.target.checked)}
                                    disabled={vehicleId === null}
                                />

                                {vehicleId !== null && (
                                    <Button
                                        variant="link"
                                        onClick={handleClearVehicle}
                                        className="p-0"
                                        style={{ textDecoration: 'none' }}
                                    >
                                        Clear selection
                                    </Button>
                                )}
                            </div>
                        </Form.Group>
                    </Col>

                    <Col md={5}>
                        <Form.Group>
                            <Form.Label className="form-label">Search by Reservation</Form.Label>
                            <InputGroup>
                                <Form.Control
                                    type="number"
                                    placeholder="Enter Reservation ID"
                                    value={reservationIdInput}
                                    onChange={(e) => setReservationIdInput(e.target.value)}
                                />
                                <Button variant="primary" onClick={handleReservationSearch}>Search</Button>
                            </InputGroup>
                        </Form.Group>
                    </Col>
                </Row>
            </div>

            <div className="map-wrapper">
                {loading && (
                    <div className="map-loader">
                        <Spinner animation="border" role="status">
                            <span className="visually-hidden">Loading...</span>
                        </Spinner>
                    </div>
                )}
                <MapContainer center={mapCenter} zoom={mapZoom} scrollWheelZoom={true} style={{ height: '100%', width: '100%' }}>
                    <MapUpdater mapCenter={mapCenter} mapZoom={mapZoom} />

                    <TileLayer
                        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                    />
                    {coordinates.map((coord) => (
                        coord.latitude && coord.longitude && (
                            <Marker key={coord.trackingId} position={[coord.latitude, coord.longitude]}>
                                <Popup>
                                    <strong>Vehicle ID:</strong> {coord.vehicleId} <br />
                                    <strong>Reservation ID:</strong> {coord.reservationId || 'N/A'} <br />
                                    <strong>Timestamp:</strong> {new Date(coord.timestamp!).toLocaleString()}
                                </Popup>
                            </Marker>
                        )
                    ))}
                    {path.length > 0 && <Polyline pathOptions={{ color: 'blue' }} positions={path} />}
                </MapContainer>
            </div>

            <Modal show={showVehicleModal} onHide={() => setShowVehicleModal(false)} size="lg">
                <Modal.Header closeButton>
                    <Modal.Title>Select a Vehicle</Modal.Title>
                </Modal.Header>
                <Modal.Body style={{ maxHeight: '70vh', overflowY: 'auto' }}>
                    <Form.Group className="mb-3">
                        <Form.Control
                            type="text"
                            placeholder="Search by license plate or model..."
                            value={vehicleSearch}
                            onChange={e => setVehicleSearch(e.target.value)}
                            autoFocus
                        />
                    </Form.Group>
                    <Table striped bordered hover responsive>
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>License Plate</th>
                            <th>Model</th>
                            <th>Status</th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        {allVehicles && allVehicles
                            .filter(v =>
                                v.licensePlate.toLowerCase().includes(vehicleSearch.toLowerCase()) ||
                                v.carModel.toLowerCase().includes(vehicleSearch.toLowerCase())
                            )
                            .map(vehicle => (
                                <tr key={vehicle.vehicleId}>
                                    <td>{vehicle.vehicleId}</td>
                                    <td>{vehicle.licensePlate}</td>
                                    <td>{vehicle.carModel}</td>
                                    <td>{vehicle.status}</td>
                                    <td>
                                        <Button
                                            size="sm"
                                            variant="success"
                                            onClick={() => {
                                                setVehicleId(vehicle.vehicleId);
                                                setSelectedVehicleIdentifier(`ID: ${vehicle.vehicleId} - ${vehicle.licensePlate}`);
                                                setShowVehicleModal(false);
                                                setVehicleSearch('');
                                            }}
                                        >
                                            Select
                                        </Button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </Table>
                </Modal.Body>
            </Modal>
        </div>
    );
};

export default VehicleTrackingDashboard;