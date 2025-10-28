import React, {useCallback, useEffect, useState} from 'react';
import {Button, Col, Row, Spinner, Form} from 'react-bootstrap';
import {useNavigate, useParams} from 'react-router-dom';
import {Reservation} from '../utils/interfaces.ts';
import {toast} from 'react-toastify';
import {HiArrowUturnLeft} from 'react-icons/hi2';
import {PiNotePencilThin} from 'react-icons/pi';
import { FaKey, FaCheckCircle } from 'react-icons/fa';
import '../style/form.css';
import '../style/list.css';
import {useUser} from "./UserContext.tsx";
import API from '../service/API.ts';

const ReservationDetail: React.FC = () => {
    const {id} = useParams<{ id: string }>();
    const [reservation, setReservation] = useState<Reservation | null>(null);
    const [loading, setLoading] = useState(true);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const navigate = useNavigate();
    const {dbUser, isLoading: isUserLoading} = useUser();

    const [vehicleModel, setVehicleModel] = useState<string>('');
    const [userName, setUserName] = useState<string>('');

    const fetchReservation = useCallback(async () => {
        if (!id) return;
        setLoading(true);
        try {
            const data = await API.getReservationById(Number(id));
            if (data) {
                setReservation(data);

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
                setReservation(null);
            }
        } catch (error: any) {
            toast.error(`Error: ${error.message || 'Failed to fetch reservation'}`);
        } finally {
            setLoading(false);
        }
    }, [id]);

    useEffect(() => {
        void fetchReservation();
    }, [fetchReservation]);

    const handlePickup = async () => {
        if (!reservation) return;
        setIsSubmitting(true);
        try {
            await API.pickupReservation(reservation.reservationId);
            toast.success('Vehicle picked up successfully! The reservation is now active.');
            await fetchReservation();
        } catch (error: any) {
            toast.error(`Pickup failed: ${error.message}`);
        } finally {
            setIsSubmitting(false);
        }
    };

    const determinePermissions = () => {
        const defaultPermissions = { canView: false, canEdit: false, canPickup: false, canReturn: false };
        if (!dbUser || !reservation) return defaultPermissions;
        const userRole = dbUser.role;
        const status = reservation.status;
        if (userRole === "MANAGER" || userRole === "STAFF") {
            return { canView: true, canEdit: true, canPickup: status === "CONFIRMED", canReturn: status === "IN_USE" };
        }
        if (userRole === "CUSTOMER") {
            const isOwner = dbUser.id === reservation.userId;
            return { ...defaultPermissions, canView: isOwner };
        }
        return defaultPermissions;
    };

    const formatDateTime = (date: string) => new Date(date).toLocaleString();
    const formatDate = (date: string) => new Date(date).toLocaleDateString();

    if (loading || isUserLoading) {
        return (
            <div className="layout-container text-center mt-5">
                <Spinner animation="border"/>
                <p>Loading reservation details...</p>
            </div>
        );
    }

    if (!reservation) {
        return (
            <div className="layout-container text-center mt-5">
                <p>Reservation not found.</p>
                <Button variant="secondary" onClick={() => navigate(-1)}>Go Back</Button>
            </div>
        );
    }

    const {canView, canEdit, canPickup, canReturn} = determinePermissions();

    if (!canView) {
        return (
            <div className="form-container text-center">
                <h2 className="text-danger p-4">Access Denied</h2>
                <p>You do not have permission to view this reservation.</p>
                <Button variant="primary" onClick={() => navigate(-1)}>Go Back</Button>
            </div>
        );
    }

    return (
        <div className="form-container">
            <div className="form-container-title">
                <div className="form-title-left">
                    <HiArrowUturnLeft className="back-button" onClick={() => navigate(`/ui/reservations/`)}/>
                    <h2>Reservation #{reservation.reservationId}</h2>
                </div>
                <div className="form-title-actions">
                    {canEdit && (
                        <PiNotePencilThin
                            className="edit-button"
                            onClick={() => navigate(`/ui/reservations/${reservation.reservationId}/edit`)}
                        />
                    )}
                </div>
            </div>

            <Form>
                <Row>
                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>Start Date</Form.Label>
                            <Form.Control readOnly value={formatDateTime(reservation.startDate)} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>End Date</Form.Label>
                            <Form.Control readOnly value={formatDateTime(reservation.endDate)} />
                        </Form.Group>
                        {reservation.returnDate && (
                            <Form.Group className="mb-3">
                                <Form.Label>Actual Return Date</Form.Label>
                                <Form.Control readOnly value={formatDate(reservation.returnDate)} />
                            </Form.Group>
                        )}
                    </Col>

                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>User</Form.Label>
                            <Form.Control readOnly value={userName || 'Loading...'} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Vehicle</Form.Label>
                            <Form.Control readOnly value={vehicleModel || 'Loading...'} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Status</Form.Label>
                            <div>
                                <span className={`status-badge status-${reservation.status?.toLowerCase()}`}>
                                    {reservation.status}
                                </span>
                            </div>
                        </Form.Group>
                    </Col>
                </Row>
            </Form>

            <div className="mt-4 pt-4 border-top d-flex flex-wrap gap-2">
                {canPickup && (
                    <Button variant="success" onClick={handlePickup} disabled={isSubmitting}>
                        {isSubmitting ? (
                            <><Spinner as="span" animation="border" size="sm" role="status" aria-hidden="true"/> Processing...</>
                        ) : (
                            <><FaKey className="me-2"/> Pickup Vehicle</>
                        )}
                    </Button>
                )}
                {canReturn && (
                    <Button variant="info" onClick={() => navigate(`/ui/reservations/${reservation.reservationId}/return`)}>
                        <FaCheckCircle className="me-2"/> Return Vehicle
                    </Button>
                )}
                {(reservation.status === "PENDING_PAYMENT" || reservation.status === "PAYMENT_IN_PROGRESS") && dbUser && dbUser.id === reservation.userId && (
                    <Button variant="warning" onClick={() => navigate(`/ui/payment/${reservation.reservationId}`)}>
                        Go to Payment
                    </Button>
                )}
            </div>
        </div>
    );
};

export default ReservationDetail;