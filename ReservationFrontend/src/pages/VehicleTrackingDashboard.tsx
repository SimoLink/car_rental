import React, { useState, useEffect } from 'react';
import { MapContainer, TileLayer, Marker, Popup, Polyline } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import { LatLngExpression } from 'leaflet';
import { Button, Form, Row, Col, Card, Spinner, InputGroup } from 'react-bootstrap';
import { toast } from 'react-toastify';
import API from '../service/API';
import { Coordinate } from '../utils/interfaces';

import L from 'leaflet';
import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';

let DefaultIcon = L.icon({
    iconUrl: icon,
    shadowUrl: iconShadow,
    iconAnchor: [12, 41]
});
L.Marker.prototype.options.icon = DefaultIcon;

const VehicleTrackingDashboard: React.FC = () => {
    const [coordinates, setCoordinates] = useState<Coordinate[]>([]);
    const [loading, setLoading] = useState(true);
    const [mapCenter, setMapCenter] = useState<LatLngExpression>([45.0703, 7.6869]); // Default: Torino
    const [mapZoom, setMapZoom] = useState(12);

    const [vehicleIdInput, setVehicleIdInput] = useState('');
    const [showAllCoords, setShowAllCoords] = useState(false);
    const [reservationIdInput, setReservationIdInput] = useState('');

    const [path, setPath] = useState<LatLngExpression[]>([]);

    const fetchLatestForAllVehicles = async () => {
        setLoading(true);
        setPath([]);
        try {
            const data = await API.getLatestCoordinatesForAllVehicles();
            setCoordinates(data);
            if (data.length > 0 && data[0].latitude && data[0].longitude) {
                setMapCenter([data[0].latitude, data[0].longitude]);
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

    const handleVehicleSearch = async () => {
        const vehicleId = parseInt(vehicleIdInput, 10);
        if (isNaN(vehicleId)) {
            toast.warn("Please enter a valid Vehicle ID.");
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
                    setMapCenter(positions[0]);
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
        setVehicleIdInput('');

        try {
            const data = await API.getAllCoordinatesByReservation(reservationId);
            setCoordinates(data);
            if (data.length > 0) {
                const positions = data
                    .filter(c => c.latitude != null && c.longitude != null)
                    .map(c => [c.latitude!, c.longitude!] as LatLngExpression);
                setPath(positions);
                setMapCenter(positions[0]);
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

    const handleReset = () => {
        setVehicleIdInput('');
        setReservationIdInput('');
        setShowAllCoords(false);
        void fetchLatestForAllVehicles();
    }

    return (
        <div className="container mt-4">
            <h1 className="mb-3">Vehicle Tracking Dashboard</h1>

            <Card className="mb-4">
                <Card.Body>
                    <Row className="align-items-end">
                        <Col md={5}>
                            <Form.Group>
                                <Form.Label><strong>Search by Vehicle</strong></Form.Label>
                                <InputGroup>
                                    <Form.Control
                                        type="number"
                                        placeholder="Enter Vehicle ID"
                                        value={vehicleIdInput}
                                        onChange={(e) => setVehicleIdInput(e.target.value)}
                                    />
                                    <Button variant="primary" onClick={handleVehicleSearch}>Search</Button>
                                </InputGroup>
                                <Form.Check
                                    type="switch"
                                    id="all-coords-switch"
                                    label="Show full history"
                                    className="mt-2"
                                    checked={showAllCoords}
                                    onChange={(e) => setShowAllCoords(e.target.checked)}
                                />
                            </Form.Group>
                        </Col>
                        <Col md={5}>
                            <Form.Group>
                                <Form.Label><strong>Search by Reservation</strong></Form.Label>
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
                        <Col md={2} className="d-flex justify-content-end">
                            <Button variant="secondary" onClick={handleReset}>Reset View</Button>
                        </Col>
                    </Row>
                </Card.Body>
            </Card>

            <div style={{ height: '65vh', width: '100%', position: 'relative' }}>
                {loading && (
                    <div className="d-flex justify-content-center align-items-center" style={{height: '100%', backgroundColor: 'rgba(0,0,0,0.1)', zIndex: 1000, position: 'absolute', width: '100%'}}>
                        <Spinner animation="border" role="status">
                            <span className="visually-hidden">Loading...</span>
                        </Spinner>
                    </div>
                )}
                <MapContainer center={mapCenter} zoom={mapZoom} scrollWheelZoom={true} style={{ height: '100%', width: '100%' }}>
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
        </div>
    );
};

export default VehicleTrackingDashboard;