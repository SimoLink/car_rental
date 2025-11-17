import '../style/homepage.css';
import { Card, Button, Row, Col, Container } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { useUser } from "./UserContext.tsx";
import Car from '../assets/Car.png';
import {
    BoxSeam,
    CarFront,
    CalendarCheck,
    GeoAlt,
    Tools,
    People,
    GraphUp
} from 'react-bootstrap-icons';

import HomepageReservationForm from './HomepageReservationForm.tsx';

function Homepage() {
    const navigate = useNavigate();
    const { dbUser, isLoading } = useUser();

    const userRole = dbUser?.role;
    const isLoggedIn = !!dbUser;
    const isCustomer = userRole === "CUSTOMER";
    const isGuest = !isLoggedIn;
    const isStaffOrManager = isLoggedIn && !isCustomer;

    const canSeeReservations = userRole === "MANAGER" || userRole === "STAFF" || userRole === "CUSTOMER";
    const canSeeVehicles = userRole === "MANAGER" || userRole === "STAFF" || userRole === "FLEET_MANAGER";
    const canSeeUsers = userRole === "MANAGER";
    const canSeeTracking = userRole === "MANAGER" || userRole === "STAFF" || userRole === "FLEET_MANAGER";
    const canSeeMaintenance = userRole === "MANAGER" || userRole === "STAFF" || userRole === "FLEET_MANAGER";

    if (isLoading) {
        return (
            <div className="layout-container" style={{ minHeight: '80vh', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <p>Loading homepage...</p>
            </div>
        );
    }

    if (isGuest) {
        return (
            <div
                className="layout-container home-guest-view"
                style={{
                    minHeight: '80vh',
                    display: 'flex',
                    flexDirection: 'column',
                    justifyContent: 'center',
                    background: 'transparent',
                    boxShadow: 'none',
                    border: 'none',
                    padding: 0
                }}
            >
                <div className="hero-section" style={{
                    display: 'flex',
                    flexWrap: 'wrap',
                    alignItems: 'center',
                    justifyContent: 'center',
                    gap: 40,
                    background: "#fff",
                    borderRadius: 28,
                    padding: "48px 40px",
                    border: "1px solid #e2e6ea",
                    boxShadow: "0 10px 30px rgba(0, 0, 0, 0.07)",
                    maxWidth: 1100,
                    width: '100%',
                    margin: '0 auto'
                }}>


                    <div style={{
                        flex: "1.2 1 400px",
                        minWidth: 350,
                        textAlign: 'left'
                    }}>

                        <h1 className="mb-3" style={{
                            fontSize: '4rem',
                            fontWeight: 800,
                            color: "#1e272e"
                        }}>
                            Your Journey Begins Here.
                        </h1>

                        <h2 className="mb-4" style={{ fontSize: "1.75rem", fontWeight: 600, color: "#0d6efd" }}>
                            Rent. Drive. Explore.
                        </h2>
                        <p className="lead" style={{ color: "#495057", fontSize: 20 }}>
                            Find the perfect vehicle for any trip. At <strong>Car Rental Hub</strong>,
                            we offer a wide selection of quality cars for your business needs or weekend adventures.
                            <br /><br />
                            Enjoy simple booking, transparent pricing, and get on the road faster.
                        </p>
                    </div>

                    <div style={{
                        flex: "1 1 320px",
                        minWidth: 300,
                        maxWidth: 400
                    }}>
                        <img src={Car} alt="Car rental" style={{
                            width: "100%",
                            borderRadius: 16,
                            boxShadow: "0 8px 24px 0 rgba(0,0,0,0.10)",
                            objectFit: "cover",
                            minHeight: 220,
                            maxHeight: 280,
                            border: "3px solid #dde3e9",
                            background: "#fff"
                        }} />
                    </div>
                </div>
            </div>
        );
    }

    if (isCustomer) {
        return (
            <div className="layout-container home-customer-view">
                <div className="layout-container-title">
                    <h1 style={{ marginBottom: 0 }}>Make a New Reservation</h1>
                </div>
                <p className="lead" style={{ textAlign: 'left', marginBottom: '2.5rem', fontSize: '1.25rem', color: '#495057' }}>
                    Welcome, {dbUser?.name}! Let's find you a vehicle.
                </p>

                <HomepageReservationForm />
            </div>
        );
    }

    if (isStaffOrManager) {
        const canSeeAnalytics = userRole === "MANAGER";
        return (
            <div className="layout-container home-dashboard-view">
                <div className="layout-container-title">
                    <h1 style={{ marginBottom: 0 }}>Management Dashboard</h1>
                </div>
                <p className="lead" style={{ textAlign: 'left', marginBottom: '2.5rem', fontSize: '1.25rem', color: '#495057' }}>
                    Welcome, {dbUser?.name}! Select a service to manage.
                </p>
                <Row>
                    <Col md={6} lg={4} className="mb-4">
                        <Card className="dashboard-card h-100">
                            <Card.Body>
                                <div className="card-icon" style={{ backgroundColor: '#e6f7ff' }}><BoxSeam color="#0056b3" /></div>
                                <Card.Title>Models</Card.Title>
                                <Card.Text>Manage car models, prices, and features.</Card.Text>
                                <Button variant="primary" onClick={() => navigate('models')}>Manage Models</Button>
                            </Card.Body>
                        </Card>
                    </Col>
                    {canSeeVehicles && (
                        <Col md={6} lg={4} className="mb-4">
                            <Card className="dashboard-card h-100">
                                <Card.Body>
                                    <div className="card-icon" style={{ backgroundColor: '#fff0e6' }}><CarFront color="#f56a00" /></div>
                                    <Card.Title>Company Vehicles</Card.Title>
                                    <Card.Text>View, add, or edit vehicles in the company fleet.</Card.Text>
                                    <Button variant="primary" onClick={() => navigate('vehicles')}>Manage Vehicles</Button>
                                </Card.Body>
                            </Card>
                        </Col>
                    )}
                    {canSeeReservations && (
                        <Col md={6} lg={4} className="mb-4">
                            <Card className="dashboard-card h-100">
                                <Card.Body>
                                    <div className="card-icon" style={{ backgroundColor: '#e6fff0' }}><CalendarCheck color="#198754" /></div>
                                    <Card.Title>Reservations</Card.Title>
                                    <Card.Text>View and manage all customer reservations.</Card.Text>
                                    <Button variant="primary" onClick={() => navigate('reservations')}>Manage Reservations</Button>
                                </Card.Body>
                            </Card>
                        </Col>
                    )}
                    {canSeeTracking && (
                        <Col md={6} lg={4} className="mb-4">
                            <Card className="dashboard-card h-100">
                                <Card.Body>
                                    <div className="card-icon" style={{ backgroundColor: '#f0e6ff' }}><GeoAlt color="#5a00f5" /></div>
                                    <Card.Title>Live Tracking</Card.Title>
                                    <Card.Text>Track the real-time location of all vehicles in use.</Card.Text>
                                    <Button variant="primary" onClick={() => navigate('tracking')}>View Map</Button>
                                </Card.Body>
                            </Card>
                        </Col>
                    )}
                    {canSeeMaintenance && (
                        <Col md={6} lg={4} className="mb-4">
                            <Card className="dashboard-card h-100">
                                <Card.Body>
                                    <div className="card-icon" style={{ backgroundColor: '#fffbe6' }}><Tools color="#cca000" /></div>
                                    <Card.Title>Maintenances</Card.Title>
                                    <Card.Text>Schedule or review vehicle maintenance logs.</Card.Text>
                                    <Button variant="primary" onClick={() => navigate('maintenance')}>Manage Maintenances</Button>
                                </Card.Body>
                            </Card>
                        </Col>
                    )}
                    {canSeeUsers && (
                        <Col md={6} lg={4} className="mb-4">
                            <Card className="dashboard-card h-100">
                                <Card.Body>
                                    <div className="card-icon" style={{ backgroundColor: '#ffe6e6' }}><People color="#dc3545" /></div>
                                    <Card.Title>Users</Card.Title>
                                    <Card.Text>Manage user roles and access permissions.</Card.Text>
                                    <Button variant="primary" onClick={() => navigate('users')}>Manage Users</Button>
                                </Card.Body>
                            </Card>
                        </Col>
                    )}
                    {canSeeAnalytics && (
                        <Col md={6} lg={4} className="mb-4">
                            <Card className="dashboard-card h-100">
                                <Card.Body>
                                    <div className="card-icon" style={{ backgroundColor: '#e6f7ff' }}><GraphUp color="#0d6efd" /></div>
                                    <Card.Title>Analytics</Card.Title>
                                    <Card.Text>View statistics, usage data, and performance reports.</Card.Text>
                                    <Button variant="primary" onClick={() => navigate('analytics')}>View Dashboard</Button>
                                </Card.Body>
                            </Card>
                        </Col>
                    )}
                </Row>
            </div>
        );
    }

    return <Container>Error loading user role.</Container>;
}

export default Homepage;