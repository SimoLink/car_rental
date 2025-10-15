import React, { useEffect, useState } from 'react';
import {Button, Col, Row, Spinner} from 'react-bootstrap';
import { useNavigate, useParams } from 'react-router-dom';
import { Reservation } from '../utils/interfaces.ts';
import { toast } from 'react-toastify';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import { PiNotePencilThin } from 'react-icons/pi';
import '../style/form.css';
import {useUser} from "./UserContext.tsx";

const ReservationDetail: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const [reservation, setReservation] = useState<Reservation | null>(null);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();

    const { dbUser, isLoading: isUserLoading } = useUser();

    const isOwner = dbUser && reservation && dbUser.id === reservation.userId;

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
            if (!id) return;
            try {
                const xsrfToken = getCookie('XSRF-TOKEN');

                const response = await fetch(`http://localhost:8084/api/v1/reservations/${id}`, {
                    method: 'GET',
                    credentials: 'include',
                    headers: {
                        'X-XSRF-TOKEN': xsrfToken,
                    },
                });
                if (!response.ok) {
                    const errorData = await response.json();
                    throw {
                        message: errorData.detail,
                        status: response.status,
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

    const determinePermissions = () => {
        if (!dbUser || !reservation) {
            return { canView: false, canEdit: false };
        }

        const userRole = dbUser.role;

        if (userRole === "MANAGER" || userRole === "STAFF") {
            return { canView: true, canEdit: true };
        }

        if (userRole === "CUSTOMER") {
            const isOwner = dbUser.id === reservation.userId;
            return { canView: isOwner, canEdit: false };
        }

        return { canView: false, canEdit: false };
    };

    if (loading || isUserLoading) {
        return (
            <div className="text-center mt-5">
                <Spinner animation="border" />
                <p>Loading reservation details...</p>
            </div>
        );
    }

    if (!reservation) {
        return (
            <div className="text-center mt-5">
                <p>Reservation not found.</p>
            </div>
        );
    }

    const { canView, canEdit } = determinePermissions();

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
                <HiArrowUturnLeft className="back-button" onClick={() => navigate(-1)} />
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
            <Row className="mb-3">
                <Col md={4}><strong>Vehicle ID:</strong></Col>
                <Col md={8}>{reservation.vehicleId}</Col>
            </Row>
            <Row className="mb-3">
                <Col md={4}><strong>User ID:</strong></Col>
                <Col md={8}>{reservation.userId}</Col>
            </Row>
            {(reservation.status === "PENDING_PAYMENT" || reservation.status === "PAYMENT_IN_PROGRESS") && isOwner && (
                <Button
                    variant="warning"
                    onClick={() => navigate(`/ui/payment/${reservation.reservationId}`)}
                >
                    Payment pending
                </Button>
            )}
        </div>
    );
};

export default ReservationDetail;