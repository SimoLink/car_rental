import '../style/homepage.css'
import { Card, Button, Row, Col, Container } from 'react-bootstrap'
import { useNavigate } from 'react-router-dom';
import { useUser } from "./UserContext.tsx";
import Car from '../assets/Car.png';

function Homepage() {
    const navigate = useNavigate();

    const { dbUser, isLoading } = useUser();

    const userRole = dbUser?.role;
    const canSeeReservations = userRole === "MANAGER" || userRole === "STAFF" || userRole === "CUSTOMER";
    const canSeeVehicles = userRole === "MANAGER" || userRole === "STAFF" || userRole === "FLEET_MANAGER";
    const canSeeUsers = userRole === "MANAGER";

    if (isLoading) {
        return (
            <Container className="home-container" style={{ minHeight: '92vh', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <p>Loading homepage...</p>
            </Container>
        );
    }

    return (
        <Container className="home-container" style={{ minHeight: '92vh', display: 'flex', flexDirection: 'column', justifyContent: 'center' }}>
            <div className="hero-section" style={{
                display: 'flex',
                flexWrap: 'wrap',
                alignItems: 'center',
                justifyContent: 'center',
                gap: 40,
                marginTop: 40,
                marginBottom: 50,
                background: "#f8fafc",
                borderRadius: 28,
                boxShadow: "0 2px 16px 0 rgba(50,60,70,0.05)",
                padding: "38px 36px",
                border: "1.5px solid #e2e6ea"
            }}>
                <div style={{ flex: "1 1 300px", minWidth: 260, maxWidth: 480 }}>
                    <h1 className="display-4 mb-3" style={{ fontWeight: 800, color: "#1e272e" }}>
                        Welcome!
                    </h1>
                    <h2 className="mb-3" style={{ fontSize: "1.6rem", fontWeight: 600, color: "#4078c0" }}>
                        Rent. Drive. Explore.
                    </h2>
                    <p className="lead" style={{ color: "#444", fontSize: 20 }}>
                        <strong>Car Rental Hub</strong> is not just a platform.<br />
                        It is a journey—a metaphysical odyssey into the very essence of vehicular temporality.<br /><br />
                        In a world where the only constant is perpetual mobility, <span style={{ color: "#4078c0" }}>we believe</span> that to rent is not merely to possess, but to participate in the universal flow of automotive existence.
                    </p>
                    <p className="mb-2" style={{ fontWeight: 500, color: "#387e3f" }}>
                        Our mission? To harmoniously intertwine the digital with the mechanical, making mobility not just accessible, but almost unnecessarily flexible.
                    </p>
                </div>
                <div style={{ flex: "1 1 300px", minWidth: 260, maxWidth: 400 }}>
                    <img src={Car}
                         alt="Car rental"
                         style={{
                             width: "100%",
                             borderRadius: 16,
                             boxShadow: "0 8px 24px 0 rgba(0,0,0,0.10)",
                             objectFit: "cover",
                             minHeight: 220,
                             maxHeight: 280,
                             border: "3px solid #dde3e9",
                             background: "#fff"
                         }}
                    />
                </div>
            </div>

            <hr style={{ margin: "0 auto 36px auto", width: 130, borderTop: "2.5px solid #dde3e9" }} />

            <Row className="justify-content-center" style={{ gap: "32px 0" }}>
                <Col md={5} className="mb-4">
                    <Card className="custom-card shadow-sm h-100">
                        <Card.Body className="d-flex flex-column align-items-center justify-content-center">
                            <Card.Title className="mb-2" style={{ fontSize: "1.3rem", fontWeight: 700 }}>Car Models</Card.Title>
                            <Card.Text className="text-muted mb-3 text-center" style={{ fontSize: "1rem" }}>
                                Immerse yourself in a catalog so vast that even Schrödinger's cat could find the perfect ride—simultaneously.
                            </Card.Text>
                            <Button className='button-card' onClick={() => navigate('models')}>
                                View Models
                            </Button>
                        </Card.Body>
                    </Card>
                </Col>
                {canSeeVehicles && (
                    <Col md={5} className="mb-4">
                        <Card className="custom-card shadow-sm h-100">
                            <Card.Body className="d-flex flex-column align-items-center justify-content-center">
                                <Card.Title className="mb-2" style={{ fontSize: "1.3rem", fontWeight: 700 }}>Company Vehicles</Card.Title>
                                <Card.Text className="text-muted mb-3 text-center" style={{ fontSize: "1rem" }}>
                                    Manage the fleet. Or let the fleet manage you. After all, control is but an illusion on the road of life.
                                </Card.Text>
                                <Button className='button-card' onClick={() => navigate('vehicles')}>
                                    View Vehicles
                                </Button>
                            </Card.Body>
                        </Card>
                    </Col>
                )}
                {canSeeReservations && (
                    <Col md={5} className="mb-4">
                        <Card className="custom-card shadow-sm h-100">
                            <Card.Body className="d-flex flex-column align-items-center justify-content-center">
                                <Card.Title className="mb-2" style={{ fontSize: "1.3rem", fontWeight: 700 }}>Reservations</Card.Title>
                                <Card.Text className="text-muted mb-3 text-center" style={{ fontSize: "1rem" }}>
                                    Make a reservation and embrace the paradox: by securing your car, you become both traveler and destination.
                                </Card.Text>
                                <Button className='button-card' onClick={() => navigate('reservations')}>
                                    View Reservations
                                </Button>
                            </Card.Body>
                        </Card>
                    </Col>
                )}
                {canSeeUsers && (
                    <Col md={5} className="mb-4">
                        <Card className="custom-card shadow-sm h-100">
                            <Card.Body className="d-flex flex-column align-items-center justify-content-center">
                                <Card.Title className="mb-2" style={{ fontSize: "1.3rem", fontWeight: 700 }}>Users</Card.Title>
                                <Card.Text className="text-muted mb-3 text-center" style={{ fontSize: "1rem" }}>
                                    Venture into the user directory—where every click echoes in the eternity of access control.
                                </Card.Text>
                                <Button className='button-card' onClick={() => navigate('users')}>
                                    View Users
                                </Button>
                            </Card.Body>
                        </Card>
                    </Col>
                )}
            </Row>

            <div style={{ marginTop: 50, textAlign: 'center', color: "#73818a", fontSize: 16, maxWidth: 680, marginLeft: "auto", marginRight: "auto" }}>
                <p>
                    <strong>Why choose Car Rental Hub?</strong><br />
                    <span style={{ color: "#4d84a9" }}>
                        ✔ Wide selection &nbsp;✔ Transparent pricing &nbsp;✔ 24/7 support &nbsp;✔ Flexible rentals
                    </span>
                </p>
                <p>
                    <em>
                        At Car Rental Hub, we believe that every journey is not just a movement in space, but a movement in spirit.
                        <br />
                        Our algorithms work tirelessly—sometimes even when nobody asked them to—crafting the perfect rental experience, all while pondering the deeper meaning of “mobility.”
                        <br />
                        Start your journey today, for tomorrow is already fully booked.
                    </em>
                </p>
            </div>
            <footer style={{ textAlign: 'center', marginTop: 36, color: "#bbc6d0", fontSize: 14 }}>
                &copy; {new Date().getFullYear()} Car Rental Hub &middot; University Project Demo
            </footer>
        </Container>
    );
}

export default Homepage;
