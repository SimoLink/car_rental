import React, {useEffect, useRef, useState} from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Button, Spinner } from 'react-bootstrap';
import { toast } from 'react-toastify';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import '../style/form.css';
import API from '../service/API.ts';

const AddPayment: React.FC = () => {
    const { reservationId } = useParams<{ reservationId: string }>();
    const navigate = useNavigate();
    const popupRef = useRef<Window | null>(null);
    const [loading, setLoading] = useState(false);
    const [status, setStatus] = useState<string | null>(null);

    const [paymentInfo, setPaymentInfo] = useState<any>(null);

    useEffect(() => {
        const loadPayment = async () => {
            try {
                if (!reservationId) return;
                const result = await API.getPaymentByReservation(Number(reservationId));
                setPaymentInfo(result);
            } catch (err: unknown) {
                let errorMessage = "An unknown error occurred.";

                if (err instanceof Error) {
                    errorMessage = err.message;
                }

                // Stampa l'errore nella console per il debugging
                console.error(errorMessage);

                // Utilizza l'errore per il messaggio di notifica
                toast.error(`Error while retrieving amount: ${errorMessage}`);
            }
        };
        loadPayment();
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
                            //navigate(`/ui/payment/details/${token}`);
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

        return (
        <div className="form-container">
            <h2 className="form-container-title">
                <HiArrowUturnLeft className="back-button" onClick={() => navigate(-1)} />
                Payment for Reservation #{reservationId}
            </h2>
            {paymentInfo && (
                <p><strong>Amount to be paid:</strong> €{paymentInfo.amount}</p>
            )}
            {loading && (
                <p>
                    <strong>
                        Attention:<br />
                        Your session on this page has ended.<br />
                        You can close this tab and continue using the app in the newly opened window,<br />
                        or log in again here to proceed.
                    </strong>
                </p>
            )}
            <Button
                variant="success"
                onClick={handleSubmit}
                disabled={loading}
            >
                {loading ? <Spinner size="sm" animation="border" /> : "Paypal payment"}
            </Button>

            {status && (
                <div className="mt-4">
                    <h4 style={{ color: 'red' }}>Payment could not be completed, please try again.</h4>
                </div>
            )}
        </div>
    );
};

export default AddPayment;
