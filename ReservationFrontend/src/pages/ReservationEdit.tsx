import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import API from '../service/API.ts';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import { LiaCheckCircle } from 'react-icons/lia';
import '../style/form.css';
import { Form, Row, Col, Spinner, Button, Modal, Table } from 'react-bootstrap'; // Aggiungi Button, Modal, Table
import { Reservation, VehicleWithDetails } from '../utils/interfaces.ts'; // Aggiungi VehicleWithDetails

const ReservationEdit: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();
    const [reservation, setReservation] = useState<Reservation | null>(null);
    const [loading, setLoading] = useState(true);
    const [selectedDamages, setSelectedDamages] = useState<number[]>([]);
    const [showVehicleModal, setShowVehicleModal] = useState(false);
    const [availableVehicles, setAvailableVehicles] = useState<VehicleWithDetails[]>([]);
    const [selectedVehicleModel, setSelectedVehicleModel] = useState<string>(''); // Per mostrare "Marca Modello"
    const [vehicleSearch, setVehicleSearch] = useState('');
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
                if (data.vehicleId) {
                    try {
                        // Assumendo che tu abbia una funzione API per ottenere tutti i veicoli
                        // e una per i modelli, o una specifica per ottenere un veicolo per ID
                        const allVehicles = await API.getAllVehicles(0, 1000, null, '', '', '', ''); // Potrebbe essere inefficiente, meglio un getById se l'hai
                        const carModels = await API.getAllCarModels(0, 100, '', '', '', '', '', null, null, '');

                        const currentVehicle = allVehicles?.find(v => v.vehicleId === data.vehicleId);
                        if (currentVehicle && carModels) {
                            const modelDetails = carModels.find(cm => cm.model === currentVehicle.carModel);
                            if (modelDetails) {
                                setSelectedVehicleModel(`${modelDetails.brand} ${modelDetails.model}`);
                            }
                        }
                    } catch (e) {
                        console.error("Could not fetch initial vehicle details", e);
                        setSelectedVehicleModel(`Vehicle ID: ${data.vehicleId}`); // Fallback
                    }
                }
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

    // in ReservationEdit.tsx

    const openVehicleModal = async () => {
        if (!reservation?.startDate || !reservation?.endDate) {
            toast.error("Reservation dates are not available.");
            return;
        }

        try {
            // --- CHIAMATA API CON ORDINAMENTO PER KM ---
            const vehicles = await API.getAvailableVehicles(
                reservation.startDate,
                reservation.endDate,
                0,
                100, // o un numero più alto se necessario
                'kilometresTravelled', // <-- CAMPO DI ORDINAMENTO
                'ASC'                  // <-- DIREZIONE: 'ASC' (dal più basso al più alto), o 'DESC' (dal più alto al più basso)
            );

            // Il resto della logica per arricchire i dati dei veicoli
            const carModels = await API.getAllCarModels(0, 100, '', '', '', '', '', null, null, '');

            if (vehicles && carModels) {
                const vehiclesWithDetails = vehicles.map(vehicle => {
                    const modelDetails = carModels.find(cm => cm.model === vehicle.carModel);
                    return { ...vehicle, carModelDetails: modelDetails ?? { model: vehicle.carModel } };
                });
                setAvailableVehicles(vehiclesWithDetails as VehicleWithDetails[]);
                setShowVehicleModal(true);
            } else {
                setAvailableVehicles([]);
                setShowVehicleModal(true);
            }
        } catch (error: unknown) {
            if (error instanceof Error) {
                toast.error(`Error loading vehicles: ${error.message}`);
            } else if (typeof error === 'object' && error !== null && 'message' in error) {
                const err = error as { message: string; status: number };
                toast.error(`Error loading vehicles: ${err.message} (Status: ${err.status})`);
            } else {
                toast.error("Error loading vehicles.");
            }
        }
    };

    const handleChange = (field: keyof Reservation, value: string | number) => {
        setReservation((prev) => {
            if (!prev) return null;

            const newState = { ...prev, [field]: value };

            // --- OTTIMIZZAZIONE AGGIUNTA QUI ---
            // Se la data di inizio o fine viene cambiata, resetta il veicolo
            // perché quello precedente potrebbe non essere più disponibile.
            if (field === 'startDate' || field === 'endDate') {
                newState.vehicleId = 0; // O null, a seconda della tua interfaccia
                setSelectedVehicleModel(''); // Svuota anche il campo di testo
            }
            // --- FINE OTTIMIZZAZIONE ---

            return newState;
        });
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
                            <Form.Label>Vehicle</Form.Label>
                            <div className="input-group">
                                <Form.Control
                                    type="text"
                                    value={selectedVehicleModel}
                                    placeholder="Click 'Change' to choose a vehicle"
                                    readOnly
                                />
                                <Button
                                    variant="primary"
                                    onClick={() => void openVehicleModal()} // Aggiungeremo questa funzione tra poco
                                >
                                    Change
                                </Button>
                            </div>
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

            <Modal show={showVehicleModal} onHide={() => setShowVehicleModal(false)} size="xl">
                <Modal.Header closeButton>
                    <Modal.Title>Select an Available Vehicle</Modal.Title>
                </Modal.Header>
                <Modal.Body style={{ maxHeight: '70vh', overflowY: 'auto' }}>
                    <Form.Group className="mb-3" controlId="vehicleSearch">
                        <Form.Control
                            type="text"
                            placeholder="Search by model or brand"
                            value={vehicleSearch}
                            onChange={e => setVehicleSearch(e.target.value)}
                            autoFocus
                        />
                    </Form.Group>
                    {availableVehicles.length > 0 ? (
                        <Table striped bordered hover responsive>
                            <thead>
                            <tr>
                                <th>Model</th>
                                <th>Brand</th>
                                <th>Year</th>
                                <th>Kilometres</th> {/* Potresti voler aggiungere questa colonna! */}
                                <th>Engine</th>
                                <th>Transmission</th>
                                <th>Daily Cost (€)</th>
                                <th></th>
                            </tr>
                            </thead>
                            <tbody>
                            {availableVehicles.filter(v =>
                                (v.carModelDetails.model?.toLowerCase().includes(vehicleSearch.toLowerCase()) ||
                                    v.carModelDetails.brand?.toLowerCase().includes(vehicleSearch.toLowerCase()))
                            ).map((v) => (
                                <tr key={v.vehicleId}>
                                    <td>{v.carModelDetails.model}</td>
                                    <td>{v.carModelDetails.brand}</td>
                                    <td>{v.carModelDetails.modelYear}</td>
                                    <td>{v.kilometresTravelled.toLocaleString()} km</td> {/* Visualizza i KM */}
                                    <td>{v.carModelDetails.engineType}</td>
                                    <td>{v.carModelDetails.transmissionType}</td>
                                    <td>{v.carModelDetails.costPerDay}</td>
                                    <td>
                                        <Button
                                            size="sm"
                                            variant="success"
                                            onClick={() => {
                                                // Aggiorna sia l'ID nello stato della prenotazione...
                                                handleChange("vehicleId", v.vehicleId);
                                                // ...sia il modello visualizzato
                                                setSelectedVehicleModel(`${v.carModelDetails.brand} ${v.carModelDetails.model}`);
                                                setShowVehicleModal(false);
                                            }}
                                        >
                                            Select
                                        </Button>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </Table>
                    ) : (
                        <p className="text-center">No vehicles available for the selected time period.</p>
                    )}
                </Modal.Body>
            </Modal>
        </div>
    );
};

export default ReservationEdit;
