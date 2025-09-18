import React, { useEffect, useState } from 'react';
import { Spinner } from 'react-bootstrap';

const PaymentFail: React.FC = () => {
    const [secondsLeft, setSecondsLeft] = useState(5);

    useEffect(() => {
        const countdown = setInterval(() => {
            setSecondsLeft(prev => prev - 1);
        }, 1000);

        const timer = setTimeout(() => {
            if (window.opener && !window.opener.closed) {
                window.close();
            }
        }, 5000);

        return () => {
            clearInterval(countdown);
            clearTimeout(timer);
        };
    }, []);

    return (
        <div className="form-container d-flex flex-column align-items-center justify-content-center text-center" style={{ minHeight: '50vh' }}>
            <h2 className="form-container-title mb-4" style={{ color: '#dc132b' }}>
                ❌ Payment Failed
            </h2>
            <p className="mb-3">
                Your payment has been processed wrongly.
            </p>
            <p>
                This window will close automatically in <strong>{secondsLeft} {secondsLeft === 1 ? 'second' : 'seconds'}</strong>.<br />
                Or you can manually close this window.
            </p>
            <Spinner animation="border" variant="danger" className="mt-4" />
        </div>
    );
};

export default PaymentFail;