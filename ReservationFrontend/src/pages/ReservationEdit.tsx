import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Form, Row, Col, Spinner } from 'react-bootstrap';
import { Reservation } from '../utils/interfaces.ts';
import { toast } from 'react-toastify';
import API from '../service/API.ts';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import { LiaCheckCircle } from 'react-icons/lia';
import '../style/form.css';

const ReservationEdit: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();
    const [reservation, setReservation] = useState<Reservation | null>(null);
    const [loading, setLoading] = useState(true);
    const [selectedDamages, setSelectedDamages] = useState<number[]>([]);
    const damageOptions = [
        { label: "Scratches", value: 5 },
        { label: "Dent", value: 10 },
        { label: "Returned dirty", value: 3 },
        { label: "Failure to refuel", value: 7 },
        { label: "Delay in return", value: 4 },
        { label: "Broken window", value: 15 },
        { label: "Damaged tires", value: 12 },
        { label: "Damaged interior", value: 8 },
    ];
    function getCookie(name: string): string {
        const value = `; ${document.cookie}`;
        const parts = value.split(`; ${name}=`);
        if (parts.length === 2) {
            const cookie = parts.pop()?.split(';').shift();
            return cookie ?? '';
        }
        return '';
    }
    useEffect(() => {
        const fetchReservation = async () => {
            try {
                const xsrfToken = getCookie('XSRF-TOKEN');

                const response = await fetch(`http://localhost:8084/api/v1/reservations/${id}`, {
                    method: 'GET',
                    credentials: 'include',
                    headers: {
                        'X-XSRF-TOKEN': xsrfToken,
                    },
                });                if (!response.ok) {
                    const errorData = await response.json();
                    throw {
                        message: errorData.detail,
                        status: response.status
                    };
                }
                const data: Reservation = await response.json();
                setReservation(data);
                setLoading(false);
            } catch (error: unknown) {
                if (error instanceof Error) {
                    console.error(error);
                    toast.error(`Error: ${error.message}`);
                } else if (typeof error === 'object' && error !== null && 'message' in error && 'status' in error) {
                    const customError = error as { message: string; status: number };
                    toast.error(`Error: ${customError.message}\nCode: ${customError.status}`);
                } else {
                    console.error('Unknown error', error);
                    toast.error('An unknown error occurred.');
                }
            }

        };

        void fetchReservation();
    }, [id]);

    const handleChange = (field: keyof Reservation, value: string | number) => {
        setReservation((prev) => prev ? { ...prev, [field]: value } : null);
    };

    const handleSave = async () => {
        if (!reservation) return;
        try {
            if (reservation.status === "COMPLETED") {
                await API.returnReservation(reservation.reservationId, selectedDamages);
                toast.success('Reservation completed successfully!');
            } else {
                await API.updateReservation(reservation.reservationId, reservation);
                toast.success('Reservation updated successfully!');
            }
            navigate(`/ui/reservations/${reservation.reservationId}`);
        } catch (error: unknown) {
            if (error instanceof Error) {
                console.error(error);
                toast.error(`Error: ${error.message}`);
            } else if (typeof error === 'object' && error !== null && 'message' in error && 'status' in error) {
                const customError = error as { message: string; status: number };
                toast.error(`Error: ${customError.message}\nCode: ${customError.status}`);
            } else {
                console.error('Unknown error', error);
                toast.error('An unknown error occurred.');
            }
        }

    };

    if (loading || !reservation) {
        return (
            <div className="text-center mt-5">
                <Spinner animation="border" />
                <p>Loading reservation...</p>
            </div>
        );
    }

    return (
        <div className="form-container">
            <h2 className="form-container-title">
                <HiArrowUturnLeft className="back-button" onClick={() => navigate(-1)} />
                Edit Reservation #{reservation.reservationId}
                <LiaCheckCircle className="save-button-icon" onClick={handleSave} />
            </h2>

            <Form>
                <Row>
                    <Col md={4}>
                        <Form.Group className="mb-3">
                            <Form.Label>Start Date</Form.Label>
                            <Form.Control
                                type="datetime-local"
                                value={reservation.startDate.slice(0, 16)}
                                onChange={(e) => handleChange("startDate", e.target.value)}
                            />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>End Date</Form.Label>
                            <Form.Control
                                type="datetime-local"
                                value={reservation.endDate.slice(0, 16)}
                                onChange={(e) => handleChange("endDate", e.target.value)}
                            />
                        </Form.Group>
                    </Col>
                    <Col md={4}>
                        <Form.Group className="mb-3">
                            <Form.Label>Vehicle ID</Form.Label>
                            <Form.Control
                                type="number"
                                value={reservation.vehicleId}
                                onChange={(e) => handleChange("vehicleId", parseInt(e.target.value))}
                            />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>User ID</Form.Label>
                            <Form.Control
                                type="number"
                                value={reservation.userId}
                                onChange={(e) => handleChange("userId", parseInt(e.target.value))}
                            />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Status</Form.Label>
                            <Form.Select
                                value={reservation.status}
                                onChange={(e) => handleChange("status", e.target.value)}
                            >
                                <option value="CONFIRMED">CONFIRMED</option>
                                <option value="IN_USE">IN USE</option>
                                <option value="COMPLETED">COMPLETED</option>
                            </Form.Select>
                        </Form.Group>
                        {reservation.status === 'COMPLETED' && (
                            <Form.Group className="mb-3">
                                <Form.Label>Detected Damages</Form.Label>
                                <div>
                                    {damageOptions.map((damage) => (
                                        <Form.Check
                                            key={damage.label}
                                            type="checkbox"
                                            label={`${damage.label} (-${damage.value})`}
                                            checked={selectedDamages.includes(damage.value)}
                                            onChange={(e) => {
                                                if (e.target.checked) {
                                                    setSelectedDamages((prev) => [...prev, damage.value]);
                                                } else {
                                                    setSelectedDamages((prev) => prev.filter((v) => v !== damage.value));
                                                }
                                            }}
                                        />
                                    ))}
                                </div>
                            </Form.Group>
                        )}


                    </Col>
                </Row>
            </Form>
        </div>
    );
};

export default ReservationEdit;
