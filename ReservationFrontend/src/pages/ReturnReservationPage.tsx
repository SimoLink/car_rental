import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Button, Col, Form, Row, Spinner, Alert } from 'react-bootstrap';
import { toast } from 'react-toastify';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import { LiaCheckCircle } from 'react-icons/lia';
import API from '../service/API';
import { Reservation } from '../utils/interfaces';
import '../style/form.css';
import '../style/list.css';

const damageOptions = [
    { id: 3,  label: 'Scratch on bodywork' },
    { id: 5, label: 'Dent in bodywork' },
    { id: 10, label: 'Bumper damage' },
    { id: 20, label: 'Cracked windshield' },
    { id: 22, label: 'Tire damage' }
];

const ReturnReservationPage: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();

    const [reservation, setReservation] = useState<Reservation | null>(null);

    const [returnDate, setReturnDate] = useState('');
    const [minReturnDate, setMinReturnDate] = useState('');
    const [selectedDamages, setSelectedDamages] = useState<number[]>([]);
    const [kmDriven, setKmDriven] = useState<string>('');
    const [loading, setLoading] = useState(true);
    const [isSubmitting, setIsSubmitting] = useState(false);

    const [vehicleModel, setVehicleModel] = useState<string>('');
    const [userName, setUserName] = useState<string>('');

    useEffect(() => {
        const fetchReservation = async () => {
            if (!id) return;
            try {
                const data = await API.getReservationById(Number(id));
                if (data) {
                    setReservation(data);

                    const getLocalInputString = (isoString: string) => {
                        const date = new Date(isoString);
                        return new Date(date.getTime() - date.getTimezoneOffset() * 60000)
                            .toISOString()
                            .slice(0, 16);
                    };

                    setReturnDate(getLocalInputString(data.endDate));

                    setMinReturnDate(getLocalInputString(data.startDate));

                    if (data.vehicleId) {
                        try {
                            const allVehicles = await API.getAllVehicles(0, 1000, null, '', '', '', '');
                            const carModels = await API.getAllCarModels(0, 100, '', '', '', '', '', null, null, '');
                            const currentVehicle = allVehicles?.find(v => v.vehicleId === data.vehicleId);
                            if (currentVehicle && carModels) {
                                const modelDetails = carModels.find(cm => cm.model === currentVehicle.carModel);
                                if (modelDetails) {
                                    setVehicleModel(`${modelDetails.brand} ${modelDetails.model}`);
                                } else {
                                    setVehicleModel(currentVehicle.carModel);
                                }
                            }
                        } catch (e) {
                            console.error("Could not fetch vehicle details", e);
                            setVehicleModel(`ID: ${data.vehicleId}`);
                        }
                    }
                    if (data.userId) {
                        try {
                            const user = await API.getUser(data.userId);
                            if (user) {
                                setUserName(user.name);
                            }
                        } catch (e) {
                            console.error("Could not fetch user details", e);
                            setUserName(`ID: ${data.userId}`);
                        }
                    }
                } else {
                    toast.error('Reservation not found.');
                    navigate('/reservations');
                }
            } catch (error: any) {
                toast.error(`Error: ${error.message || 'Failed to fetch reservation'}`);
            } finally {
                setLoading(false);
            }
        };

        void fetchReservation();
    }, [id, navigate]);

    const handleDamageChange = (damageId: number) => {
        setSelectedDamages(prev =>
            prev.includes(damageId)
                ? prev.filter(id => id !== damageId)
                : [...prev, damageId]
        );
    };

    const handleSubmit = async () => {
        if (!reservation || kmDriven === '') {
            toast.error("Please fill in all required fields.");
            return;
        }

        if (Number(kmDriven) < 0) {
            toast.error("Kilometres driven cannot be negative.");
            return;
        }

        setIsSubmitting(true);
        try {
            await API.returnReservation(
                reservation.reservationId,
                selectedDamages,
                returnDate,
                Number(kmDriven)
            );
            toast.success('Vehicle returned successfully!');
            navigate(`/ui/reservations/${reservation.reservationId}`);
        } catch (error: any) {
            toast.error(`Return failed: ${error.message}`);
        } finally {
            setIsSubmitting(false);
        }
    };

    if (loading) {
        return (
            <div className="layout-container text-center mt-5">
                <Spinner animation="border" />
                <p>Loading...</p>
            </div>
        );
    }

    if (!reservation) {
        return null;
    }

    if (reservation.status !== 'IN_USE') {
        return (
            <div className="layout-container text-center">
                <Alert variant="danger" className="mb-0">
                    <Alert.Heading>Invalid Action</Alert.Heading>
                    <p>This vehicle cannot be returned because its status is "{reservation.status}". A vehicle can only be returned if it is currently "IN_USE".</p>
                    <hr />
                    <div className="d-flex justify-content-end">
                        <Button onClick={() => navigate(-1)} variant="outline-danger">
                            Go Back
                        </Button>
                    </div>
                </Alert>
            </div>
        )
    }

    return (
        <div className="form-container">
            <div className="form-container-title">
                <div className="form-title-left">
                    <HiArrowUturnLeft className="back-button" onClick={() => navigate(-1)} />
                    <h2>Return Reservation #{reservation.reservationId}</h2>
                </div>
                <div className="form-title-actions">
                    <LiaCheckCircle
                        className="save-button-icon"
                        onClick={() => void handleSubmit()}
                        style={{ opacity: isSubmitting ? 0.5 : 1, pointerEvents: isSubmitting ? 'none' : 'auto' }}
                    />
                </div>
            </div>

            <Form>
                <Row>
                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>Vehicle</Form.Label>
                            <Form.Control readOnly value={vehicleModel || 'Loading...'} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>User</Form.Label>
                            <Form.Control readOnly value={userName || 'Loading...'} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Rental Period</Form.Label>
                            <Form.Control readOnly value={`${new Date(reservation.startDate).toLocaleDateString()} - ${new Date(reservation.endDate).toLocaleDateString()}`} />
                        </Form.Group>

                        <Form.Group className="mb-3" controlId="returnDate">
                            <Form.Label>Return Date and Time</Form.Label>
                            <Form.Control
                                type="datetime-local"
                                value={returnDate}
                                onChange={(e) => setReturnDate(e.target.value)}
                                min={minReturnDate}
                                required
                            />
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="kmDriven">
                            <Form.Label>Kilometres Driven</Form.Label>
                            <Form.Control
                                type="number"
                                min={0}
                                value={kmDriven}
                                onChange={(e) => setKmDriven(e.target.value)}
                                placeholder="Enter km driven"
                                required
                            />
                        </Form.Group>
                    </Col>

                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>Report Damages (if any)</Form.Label>
                            <div className="damage-options-container">
                                {damageOptions.map(option => (
                                    <Form.Check
                                        key={option.id}
                                        type="checkbox"
                                        id={`damage-${option.id}`}
                                        label={`${option.label} (-${option.id} points)`}
                                        checked={selectedDamages.includes(option.id)}
                                        onChange={() => handleDamageChange(option.id)}
                                    />
                                ))}
                            </div>
                        </Form.Group>
                    </Col>
                </Row>
            </Form>
        </div>
    );
};

export default ReturnReservationPage;