import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Button, Card, Col, Form, Row, Spinner, Alert } from 'react-bootstrap';
import { toast } from 'react-toastify';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import API from '../service/API';
import { Reservation } from '../utils/interfaces';
import '../style/form.css'; 

const damageOptions = [
    { id: 1, label: 'Graffio sulla carrozzeria' },
    { id: 2, label: 'Ammaccatura' },
    { id: 3, label: 'Danno al paraurti' },
    { id: 4, label: 'Crepa nel parabrezza' },
    { id: 5, label: 'Danno agli pneumatici' },
    { id: 6, label: 'Altro (specificare nelle note)' }
];

const ReturnReservationPage: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();

    const [reservation, setReservation] = useState<Reservation | null>(null);
    const [returnDate, setReturnDate] = useState(new Date().toISOString().split('T')[0]); 
    const [selectedDamages, setSelectedDamages] = useState<number[]>([]);
    const [loading, setLoading] = useState(true);
    const [isSubmitting, setIsSubmitting] = useState(false);

    useEffect(() => {
        const fetchReservation = async () => {
            if (!id) return;
            try {
                const data = await API.getReservationById(Number(id));
                if (data) {
                    setReservation(data);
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

    const handleSubmit = async (event: React.FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        if (!reservation) return;

        setIsSubmitting(true);
        try {
            await API.returnReservation(reservation.reservationId, selectedDamages, returnDate);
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
            <div className="text-center mt-5">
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
            <div className="form-container">
                <Alert variant="danger">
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
            <h2 className="form-container-title">
                <HiArrowUturnLeft className="back-button" onClick={() => navigate(-1)} />
                Return Vehicle for Reservation #{reservation.reservationId}
            </h2>

            <Card className="mb-4">
                <Card.Header>Reservation Summary</Card.Header>
                <Card.Body>
                    <p><strong>Vehicle ID:</strong> {reservation.vehicleId}</p>
                    <p><strong>User ID:</strong> {reservation.userId}</p>
                    <p><strong>Rental Period:</strong> {new Date(reservation.startDate).toLocaleDateString()} - {new Date(reservation.endDate).toLocaleDateString()}</p>
                </Card.Body>
            </Card>

            <Form onSubmit={handleSubmit}>
                <Form.Group as={Row} className="mb-3" controlId="returnDate">
                    <Form.Label column sm={3}>
                        Return Date
                    </Form.Label>
                    <Col sm={9}>
                        <Form.Control
                            type="date"
                            value={returnDate}
                            onChange={(e) => setReturnDate(e.target.value)}
                            required
                        />
                    </Col>
                </Form.Group>

                <Form.Group className="mb-3">
                    <Form.Label>Report Damages (if any)</Form.Label>
                    <div className="damage-options-container">
                        {damageOptions.map(option => (
                            <Form.Check
                                key={option.id}
                                type="checkbox"
                                id={`damage-${option.id}`}
                                label={option.label}
                                checked={selectedDamages.includes(option.id)}
                                onChange={() => handleDamageChange(option.id)}
                            />
                        ))}
                    </div>
                </Form.Group>

                <div className="d-grid">
                    <Button type="submit" variant="primary" disabled={isSubmitting}>
                        {isSubmitting ? (
                            <>
                                <Spinner as="span" animation="border" size="sm" role="status" aria-hidden="true" />
                                {' '}Processing...
                            </>
                        ) : (
                            'Confirm Return'
                        )}
                    </Button>
                </div>
            </Form>
        </div>
    );
};

export default ReturnReservationPage;