import React, {useEffect, useRef, useState} from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Button, Spinner, Form, Row, Col, Alert } from 'react-bootstrap';
import { toast } from 'react-toastify';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import '../style/form.css';
import API from '../service/API.ts';
import { Reservation } from '../utils/interfaces.ts';

const AddPayment: React.FC = () => {
    const { reservationId } = useParams<{ reservationId: string }>();
    const navigate = useNavigate();
    const popupRef = useRef<Window | null>(null);
    const [loading, setLoading] = useState(false);
    const [status, setStatus] = useState<string | null>(null);

    const [paymentInfo, setPaymentInfo] = useState<any>(null);
    const [reservation, setReservation] = useState<Reservation | null>(null);
    const [vehicleModel, setVehicleModel] = useState<string>('');
    const [userName, setUserName] = useState<string>('');
    const [isInfoLoading, setIsInfoLoading] = useState(true);

    useEffect(() => {
        const loadData = async () => {
            if (!reservationId) {
                toast.error("Reservation ID missing.");
                setIsInfoLoading(false);
                return;
            }

            setIsInfoLoading(true);
            try {
                const paymentResult = await API.getPaymentByReservation(Number(reservationId));
                setPaymentInfo(paymentResult);

                const reservationData = await API.getReservationById(Number(reservationId));
                setReservation(reservationData || null);

                if (reservationData) {
                    try {
                        const allVehicles = await API.getAllVehicles(0, 1000, null, '', '', '', '');
                        const carModels = await API.getAllCarModels(0, 100, '', '', '', '', '', null, null, '');
                        const currentVehicle = allVehicles?.find(v => v.vehicleId === reservationData.vehicleId);

                        if (currentVehicle && carModels) {
                            const modelDetails = carModels.find(cm => cm.model === currentVehicle.carModel);
                            if (modelDetails) {
                                setVehicleModel(`${modelDetails.brand} ${modelDetails.model}`);
                            }
                        }
                    } catch (e) { console.error("Could not fetch vehicle details", e); }

                    try {
                        const user = await API.getUser(reservationData.userId);
                        if (user) {
                            setUserName(user.name);
                        }
                    } catch (e) { console.error("Could not fetch user details", e); }
                }

            } catch (err: unknown) {
                let errorMessage = "An unknown error occurred.";
                if (err instanceof Error) {
                    errorMessage = err.message;
                }
                console.error(errorMessage);
                toast.error(`Error retrieving data: ${errorMessage}`);
            } finally {
                setIsInfoLoading(false);
            }
        };

        void loadData();
    }, [reservationId]);

    const handleSubmit = async () => {
        if (!reservationId) {
            toast.error("Reservation ID is missing.");
            return;
        }

        try {
            setLoading(true);

            let payUrl: string;
            try {
                payUrl = await API.createPayment(reservationId, {
                    startDate: "2025-01-01T00:00:00",
                    endDate: "2025-01-02T00:00:00",
                    price: 0
                });
            } catch (error: unknown) {
                toast.error("Unable to start a new payment. It may already be in progress or completed.");
                setLoading(false);
                return;
            }

            popupRef.current = window.open(payUrl, '_blank');

            const interval = setInterval(async () => {
                if (popupRef.current?.closed) {
                    clearInterval(interval);
                    toast.info("Payment window closed. Checking result...");

                    try {
                        const token = new URL(payUrl).searchParams.get("token");
                        if (!token) throw new Error("Missing token from PayPal URL");

                        const result = await API.getPayment(token);
                        setStatus(result.status);

                        if (result.status === "PAID") {
                            toast.success("Payment completed successfully");
                            navigate(`/ui/`);
                        } else if (result.status === "CANCELED") {
                            toast.warn("Payment was cancelled");
                            navigate(`/ui/payment/details/${token}`);
                        } else {
                            toast.error(`Payment not made`);
                        }
                    } catch (e: unknown) {
                        if (e instanceof Error) {
                            toast.error(`Could not verify payment: ${e.message}`);
                        } else {
                            toast.error("Could not verify payment.");
                        }
                    } finally {
                        setLoading(false);
                    }
                }
            }, 500);

        } catch (error: unknown) {
            console.error(error);
            if (error instanceof Error) {
                toast.error(`Payment failed: ${error.message}`);
            } else {
                toast.error("Payment failed.");
            }
            setLoading(false);
        }
    }

    if (isInfoLoading) {
        return (
            <div className="form-container text-center mt-5">
                <Spinner animation="border" />
                <p>Loading payment details...</p>
            </div>
        );
    }

    return (
        <div className="form-container">
            <div className="form-container-title">
                <div className="form-title-left">
                    <HiArrowUturnLeft className="back-button" onClick={() => navigate(-1)} />
                    <h2>Payment for Reservation #{reservationId}</h2>
                </div>
            </div>

            <Alert variant="info" className="mt-2">
                Please confirm the details below before proceeding to the secure payment via PayPal.
            </Alert>

            <h4 className="mt-4 mb-3" style={{ textAlign: 'left', fontWeight: 600 }}>Reservation Summary</h4>
            <Form>
                <Row>
                    <Col md={6}>
                        <Form.Group className="form-group">
                            <Form.Label>User</Form.Label>
                            <Form.Control readOnly value={userName || '...'} />
                        </Form.Group>
                        <Form.Group className="form-group">
                            <Form.Label>Vehicle</Form.Label>
                            <Form.Control readOnly value={vehicleModel || '...'} />
                        </Form.Group>
                    </Col>
                    <Col md={6}>
                        <Form.Group className="form-group">
                            <Form.Label>Start Date</Form.Label>
                            <Form.Control readOnly value={reservation ? new Date(reservation.startDate).toLocaleString() : '...'} />
                        </Form.Group>
                        <Form.Group className="form-group">
                            <Form.Label>End Date</Form.Label>
                            <Form.Control readOnly value={reservation ? new Date(reservation.endDate).toLocaleString() : '...'} />
                        </Form.Group>
                    </Col>
                </Row>
            </Form>

            <h4 className="mt-4 mb-3" style={{ textAlign: 'left', fontWeight: 600 }}>Payment Details</h4>
            <Form>
                <Row>
                    <Col md={6}>
                        <Form.Group className="form-group">
                            <Form.Label>Amount to be paid</Form.Label>
                            <div className="input-group">
                                <Form.Control
                                    type="text"
                                    value={paymentInfo ? `€${paymentInfo.amount}` : "N/A"}
                                    readOnly
                                />
                                <Button
                                    variant="success"
                                    onClick={handleSubmit}
                                    disabled={loading || !paymentInfo}
                                    className="btn-success"
                                >
                                    {loading ? <Spinner size="sm" animation="border" /> : "Paypal payment"}
                                </Button>
                            </div>
                        </Form.Group>
                    </Col>
                </Row>
            </Form>

            {loading && (
                <Alert variant="info" className="mt-4">
                    <strong>Attention:</strong><br />
                    Your session on this page has ended.<br />
                    You can close this tab and continue using the app in the newly opened window,<br />
                    or log in again here to proceed.
                </Alert>
            )}

            {status && status !== "PAID" && (
                <Alert variant="danger" className="mt-4">
                    Payment could not be completed (Status: {status}). Please try again.
                </Alert>
            )}
        </div>
    );
};

export default AddPayment;