import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Button, Col, Row, Spinner } from 'react-bootstrap';
import { toast } from 'react-toastify';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import API from '../service/API.ts';
import '../style/form.css';

const PaymentDetails: React.FC = () => {
    const { token } = useParams<{ token: string }>();
    const navigate = useNavigate();
    const [loading, setLoading] = useState(true);
    const [payment, setPayment] = useState<any>(null);

    useEffect(() => {
        const loadPayment = async () => {
            try {
                if (!token) throw new Error("Missing token");

                const result = await API.getPayment(token);
                setPayment(result);
            } catch (e: any) {
                toast.error(`Error loading payment: ${e.message}`);
            } finally {
                setLoading(false);
            }
        };
        loadPayment();
    }, [token]);

    if (loading) {
        return (
            <div className="form-container">
                <h2 className="form-container-title">Loading payment details...</h2>
                <Spinner animation="border" />
            </div>
        );
    }

    if (!payment) {
        return (
            <div className="form-container">
                <h2 className="form-container-title">Payment not found</h2>
                <Button onClick={() => navigate(-1)}>Go back</Button>
            </div>
        );
    }

    return (
        <div className="form-container">
            <h2 className="form-container-title">
                <HiArrowUturnLeft className="back-button" onClick={() => navigate(`/ui/reservations/${payment.reservationId}`)} />
                Payment Details
            </h2>
            <Row>
                <Col md={6}>
                    <p><strong>Reservation ID:</strong> {payment.reservationId}</p>
                    <p><strong>Car Model:</strong> {payment.carModel}</p>
                    <p><strong>Amount:</strong> €{payment.amount}</p>
                    <p><strong>Status:</strong> {renderStatusBadge(payment.status)}</p>
                    <p><strong>Created At:</strong> {payment.createdAt?.slice(0, 16).replace("T", " ")}</p>
                    <p><strong>Updated At:</strong> {payment.updatedAt?.slice(0, 16).replace("T", " ")}</p>
                </Col>
            </Row>
        </div>
    );
};

function renderStatusBadge(status: string) {
    let variant = 'secondary';

    switch (status) {
        case 'PAID':
            variant = 'success';
            break;
        case 'FAILED':
            variant = 'danger';
            break;
        case 'IN_PROGRESS':
            variant = 'warning';
            break;
    }

    return <span className={`badge bg-${variant}`}>{status}</span>;
}


export default PaymentDetails;
