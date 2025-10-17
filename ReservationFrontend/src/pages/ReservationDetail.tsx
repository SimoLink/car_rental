import React, {useCallback, useEffect, useState} from 'react';
import {Button, Col, Row, Spinner} from 'react-bootstrap';
import {useNavigate, useParams} from 'react-router-dom';
import {Reservation} from '../utils/interfaces.ts';
import {toast} from 'react-toastify';
import {HiArrowUturnLeft} from 'react-icons/hi2';
import {PiNotePencilThin} from 'react-icons/pi';
import { FaKey, FaCheckCircle } from 'react-icons/fa';
import '../style/form.css';
import {useUser} from "./UserContext.tsx";
import API from '../service/API.ts';

const ReservationDetail: React.FC = () => {
    const {id} = useParams<{ id: string }>();
    const [reservation, setReservation] = useState<Reservation | null>(null);
    const [loading, setLoading] = useState(true);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const navigate = useNavigate();
    const {dbUser, isLoading: isUserLoading} = useUser();

    const fetchReservation = useCallback(async () => {
        if (!id) return;
        setLoading(true);
        try {
            const data = await API.getReservationById(Number(id));
            if (data) {
                setReservation(data);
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
        if (!dbUser || !reservation) {
            return defaultPermissions;
        }

        const userRole = dbUser.role;
        const status = reservation.status;

        if (userRole === "MANAGER" || userRole === "STAFF") {
            return {
                canView: true,
                canEdit: true,
                canPickup: status === "CONFIRMED",
                canReturn: status === "IN_USE"
            };
        }

        if (userRole === "CUSTOMER") {
            const isOwner = dbUser.id === reservation.userId;
            return { ...defaultPermissions, canView: isOwner };
        }

        return defaultPermissions;
    };

    if (loading || isUserLoading) {
        return (
            <div className="text-center mt-5">
                <Spinner animation="border"/>
                <p>Loading reservation details...</p>
            </div>
        );
    }

    if (!reservation) {
        return (
            <div className="text-center mt-5">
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
            <h2 className="form-container-title">
                <HiArrowUturnLeft className="back-button" onClick={() => navigate(-1)}/>
                Reservation #{reservation.reservationId}
                {canEdit && (
                    <PiNotePencilThin
                        className="edit-button"
                        onClick={() => navigate(`/ui/reservations/${reservation.reservationId}/edit`)}
                    />
                )}
            </h2>

            <Row className="mb-3">
                <Col md={4}><strong>Start Date:</strong></Col>
                <Col md={8}>{new Date(reservation.startDate).toLocaleString()}</Col>
            </Row>
            <Row className="mb-3">
                <Col md={4}><strong>End Date:</strong></Col>
                <Col md={8}>{new Date(reservation.endDate).toLocaleString()}</Col>
            </Row>
            <Row className="mb-3">
                <Col md={4}><strong>Status:</strong></Col>
                <Col md={8}>{reservation.status}</Col>
            </Row>
            {reservation.returnDate && (
                <Row className="mb-3">
                    <Col md={4}><strong>Return Date:</strong></Col>
                    <Col md={8}>{new Date(reservation.returnDate).toLocaleDateString()}</Col>
                </Row>
            )}
            <Row className="mb-3">
                <Col md={4}><strong>Vehicle ID:</strong></Col>
                <Col md={8}>{reservation.vehicleId}</Col>
            </Row>
            <Row className="mb-3">
                <Col md={4}><strong>User ID:</strong></Col>
                <Col md={8}>{reservation.userId}</Col>
            </Row>

            <div className="mt-4 d-flex gap-2">
                {canPickup && (
                    <Button variant="success" onClick={handlePickup} disabled={isSubmitting}>
                        {isSubmitting ? (
                            <>
                                <Spinner as="span" animation="border" size="sm" role="status" aria-hidden="true"/>
                                {' '}Processing...
                            </>
                        ) : (
                            <><FaKey className="me-2"/> Pickup Vehicle</>
                        )}
                    </Button>
                )}

                {canReturn && (
                    <Button
                        variant="info"
                        onClick={() => navigate(`/ui/reservations/${reservation.reservationId}/return`)}
                    >
                        <FaCheckCircle className="me-2"/> Return Vehicle
                    </Button>
                )}
            </div>

            {(reservation.status === "PENDING_PAYMENT" || reservation.status === "PAYMENT_IN_PROGRESS") && dbUser && dbUser.id === reservation.userId && (
                <Button
                    variant="warning"
                    className="mt-4"
                    onClick={() => navigate(`/ui/payment/${reservation.reservationId}`)}
                >
                    Payment pending
                </Button>
            )}
        </div>
    );
};

export default ReservationDetail;