import React, { useEffect, useState } from 'react';
import { Spinner } from 'react-bootstrap';
import { FaCheckCircle } from 'react-icons/fa';
import '../style/form.css';

const PaymentSuccess: React.FC = () => {
    //const [secondsLeft, setSecondsLeft] = useState(5);
    const [redirecting, setRedirecting] = useState(false);

    useEffect(() => {
        // Opzionale: Recupera il token se il tuo PaymentService lo inoltra
        // Questo token serve per la chiamata GET /api/v1/orders/{token}
        const paypalOrderId = new URLSearchParams(window.location.search).get('token');

        // URL del tuo Gateway per avviare il flusso di autenticazione OAuth2
        const GATEWAY_OAUTH2_LOGIN_URL = 'http://localhost:8084/serverLogin';

        // URL a cui il Gateway dovrebbe reindirizzare dopo un login riuscito.
        // Puoi usare la stessa pagina di successo o la home page.
        // Se usi la stessa pagina, potresti dover passare il paypalOrderId di nuovo.
        const REDIRECT_AFTER_LOGIN_URL = window.location.origin + '/ui/payment/success'; // Torna a questa pagina

        // Se hai bisogno di passare il token di PayPal di nuovo:
        const finalRedirectUrl = paypalOrderId
            ? `${REDIRECT_AFTER_LOGIN_URL}?token=${paypalOrderId}`
            : REDIRECT_AFTER_LOGIN_URL;


        const initiateGatewayReauthentication = () => {
            setRedirecting(true); // Imposta lo stato di reindirizzamento
            console.log("Attempting to re-authenticate with API Gateway to restore session...");

            // Costruisci l'URL di login con il parametro redirect_uri
            // Il Gateway, dopo un silent login riuscito con Keycloak, reindirizzerà a finalRedirectUrl
            window.location.href = `${GATEWAY_OAUTH2_LOGIN_URL}?redirect_uri=${encodeURIComponent(finalRedirectUrl)}`;
        };

        // Chiama la funzione di reindirizzamento immediatamente al mount del componente
        initiateGatewayReauthentication();

        // Timer per la chiusura della finestra, SOLO SE non è un redirect.
        // Se la finestra si sta reindirizzando, il timer dovrebbe essere gestito dopo il completamento del redirect.
        // Per semplicità, possiamo mantenere il timer di 5 secondi, ma tieni presente
        // che la finestra potrebbe chiudersi prima che il redirect OAuth2 sia completo.
        // Un approccio migliore sarebbe chiudere la finestra solo dopo aver confermato
        // che la sessione è stata ristabilita E/O la chiamata GET /api/v1/orders/{token} è andata a buon fine.
        /*const countdown = setInterval(() => {
            setSecondsLeft(prev => prev - 1);
        }, 1000);

        const timer = setTimeout(() => {
            // Qui dovresti idealmente fare la chiamata GET /api/v1/orders/{paypalOrderId}
            // per confermare il pagamento, O assicurarti che la sessione sia ristabilita.
            // Se la sessione è stata ristabilita (e questa pagina si è ricaricata dopo il redirect OAuth2),
            // allora puoi procedere con la chiusura o il reindirizzamento definitivo.

            if (window.opener && !window.opener.closed) {
                window.close();
            } else {
                // Se la finestra non è stata aperta da un opener (es. redirect diretto dopo PayPal/OAuth2),
                // reindirizza l'utente alla home o a una pagina rilevante dopo il successo.
                // Questo è un fallback se window.close() non è applicabile.
                window.location.href = '/';
            }
        }, 5000); // 5 secondi dopo l'iniziale montaggio della pagina

        return () => {
            clearInterval(countdown);
            clearTimeout(timer);
        };
        */
    }, []); // Dipendenze vuote per eseguire una sola volta al mount

    return (
        <div className="form-container d-flex flex-column align-items-center justify-content-center text-center" style={{ minHeight: '50vh' }}>

            <FaCheckCircle style={{ fontSize: '64px', color: '#198754', marginBottom: '1.5rem' }} />

            <h2 className="mb-3" style={{ fontWeight: 700 }}>
                Payment Successful
            </h2>

            <p className="mb-3" style={{ fontSize: '18px', color: '#6c757d' }}>
                Your payment has been processed successfully.
            </p>

            {redirecting ? (
                <div className="mt-3">
                    <p className="mb-2">
                        <strong>Please wait, we are finalizing your session...</strong>
                    </p>
                    <p style={{ color: '#6c757d' }}>
                        You will be redirected automatically. <br/> Do not close this window.
                    </p>
                </div>
            ) : (
                <p>
                    Wait...
                </p>
            )}

            <Spinner animation="border" variant="primary" className="mt-4" style={{ width: '3rem', height: '3rem' }} />
        </div>
    );
    /*return (
        <div className="form-container d-flex flex-column align-items-center justify-content-center text-center" style={{ minHeight: '50vh' }}>
            <h2 className="form-container-title mb-4" style={{ color: '#28a745' }}>
                ✅ Payment Successful
            </h2>
            <p className="mb-3">
                Your payment has been processed successfully.
            </p>
            {redirecting ? (
                <p>
                    <strong>
                        Restoring secure session with the API Gateway... Please wait.<br />
                        You will be redirected to the homepage in a moment.<br />
                        Do not close this page and continue here.
                    </strong>
                </p>


            ) : (
                <p>
                    This window will close automatically in <strong>{secondsLeft} {secondsLeft === 1 ? 'second' : 'seconds'}</strong>.<br />
                    Or you can manually close this window.
                </p>
            )}
            <Spinner animation="border" variant="success" className="mt-4" />
        </div>
    );*/
};

export default PaymentSuccess;