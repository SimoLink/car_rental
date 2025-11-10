import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Form, Button, Row, Col, Modal, Table, Spinner } from 'react-bootstrap';
import { Reservation, VehicleWithDetails} from '../utils/interfaces.ts';
import API from '../service/API.ts';
import { toast } from 'react-toastify';
import '../style/form.css';
import '../style/list.css';
import '../style/steps.css';
import { useUser } from "./UserContext.tsx";

const STEPS = {
    DATES: 2,
    VEHICLE: 3,
    SUMMARY: 4
};

const getSafeDefaultStartDate = () => {
    const now = new Date();
    const startDate = new Date(now.getTime() + 15 * 60000);
    const local = new Date(startDate.getTime() - startDate.getTimezoneOffset() * 60000);
    return local.toISOString().slice(0, 16);
};

const HomepageReservationForm: React.FC = () => {
    const navigate = useNavigate();
    const { dbUser, isLoading } = useUser();

    const [showVehicleModal, setShowVehicleModal] = useState(false);
    const [availableVehicles, setAvailableVehicles] = useState<VehicleWithDetails[]>([]);
    const [selectedVehicleModel, setSelectedVehicleModel] = useState<string>('');
    const [vehicleSearch, setVehicleSearch] = useState('');
    const [safeStartDate] = useState(getSafeDefaultStartDate());
    const [reservation, setReservation] = useState<Reservation>({
        reservationId: 0,
        startDate: safeStartDate,
        endDate: '',
        vehicleId: 0,
        userId: '',
        status: 'CONFIRMED'
    });

    const [currentStep, setCurrentStep] = useState(STEPS.DATES);
    const firstStep = STEPS.DATES;

    useEffect(() => {
        if (dbUser && !isLoading) {
            setReservation(prev => ({ ...prev, userId: dbUser.id! }));
            setCurrentStep(STEPS.DATES);
        }
    }, [dbUser, isLoading]);


    const openVehicleModal = async () => {
        try {
            const vehicles = await API.getAvailableVehicles(
                reservation.startDate,
                reservation.endDate,
                0,
                100,
                'licensePlate',
                'ASC'
            );
            const carModels = await API.getAllCarModels(0, 100, '', '', '', '', '', null, null, '');
            if (vehicles && carModels) {
                const vehiclesWithDetails = vehicles.map(vehicle => {
                    const modelDetails = carModels.find(cm => cm.model === vehicle.carModel);
                    return { ...vehicle, carModelDetails: modelDetails ?? { model: vehicle.carModel } };
                });
                const availableOnlyVehicles = vehiclesWithDetails.filter(v => v.status === 'AVAILABLE');
                setAvailableVehicles(availableOnlyVehicles as VehicleWithDetails[]);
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
        setReservation(prev => {
            const newState = { ...prev, [field]: value };
            if (currentStep === STEPS.DATES && (field === 'startDate' || field === 'endDate')) {
                newState.vehicleId = 0;
                setSelectedVehicleModel('');
            }
            return newState;
        });
    };

    const handleSubmit = async () => {
        try {
            if (!reservation.userId) {
                toast.error("User ID is missing. Cannot create reservation.");
                return;
            }
            if (!reservation.vehicleId || reservation.vehicleId === 0) {
                toast.error("Vehicle is not selected. Cannot create reservation.");
                return;
            }

            const created = await API.addReservation(reservation);
            toast.success(`Reservation #${created.reservationId} created!`);
            navigate(`/ui/reservations/${created.reservationId}`);
        } catch (error: unknown) {
            console.error(error);
            if (error instanceof Error) {
                toast.error(`Creation failed: ${error.message}`);
            } else if (
                typeof error === 'object' &&
                error !== null &&
                'message' in error &&
                'status' in error
            ) {
                const err = error as { message: string; status: number };
                toast.error(`Creation failed: ${err.message}\nCode: ${err.status}`);
            } else {
                toast.error("Creation failed: unknown error.");
            }
        }
    };

    const isDateRangeValid = reservation.startDate && reservation.endDate && new Date(reservation.endDate) > new Date(reservation.startDate);

    const handleNext = () => {
        switch (currentStep) {
            case STEPS.DATES:
                if (!isDateRangeValid) {
                    toast.error("Please select a valid start and end date.");
                    return;
                }
                break;
            case STEPS.VEHICLE:
                if (!reservation.vehicleId) {
                    toast.error("Please select a vehicle.");
                    return;
                }
                break;
            default:
                break;
        }

        if (currentStep < STEPS.SUMMARY) {
            setCurrentStep(currentStep + 1);
        }
    };

    const handleBack = () => {
        if (currentStep > firstStep) {
            setCurrentStep(currentStep - 1);
        }
    };

    const VisualStepper = () => {
        const steps = [
            { name: 'Dates', step: STEPS.DATES },
            { name: 'Vehicle', step: STEPS.VEHICLE },
            { name: 'Summary', step: STEPS.SUMMARY }
        ];

        return (
            <div className="stepper-wrapper">
                {steps.map(({ name, step }, index) => {
                    const isActive = currentStep === step;
                    const isComplete = currentStep > step;
                    let className = 'stepper-item';
                    if (isActive) className += ' active';
                    if (isComplete) className += ' complete';

                    return (
                        <div key={step} className={className}>
                            <div className="step-counter">
                                {isComplete ? '✓' : (index + 1)}
                            </div>
                            <div className="step-name">{name}</div>
                        </div>
                    );
                })}
            </div>
        );
    };

    const renderStepContent = () => {
        switch (currentStep) {
            case STEPS.DATES:
                return (
                    <Row>
                        <Col md={6}>
                            <Form.Group className="form-group">
                                <Form.Label>Start Date</Form.Label>
                                <Form.Control
                                    type="datetime-local"
                                    value={reservation.startDate}
                                    min={safeStartDate}
                                    onChange={(e) => handleChange("startDate", e.target.value)}
                                />
                            </Form.Group>
                        </Col>
                        <Col md={6}>
                            <Form.Group className="form-group">
                                <Form.Label>End Date</Form.Label>
                                <Form.Control
                                    type="datetime-local"
                                    value={reservation.endDate}
                                    min={reservation.startDate || safeStartDate}
                                    onChange={(e) => handleChange("endDate", e.target.value)}
                                />
                            </Form.Group>
                        </Col>
                    </Row>
                );
            case STEPS.VEHICLE:
                return (
                    <Row>
                        <Col md={6}>
                            <Form.Group className="form-group">
                                <Form.Label>Vehicle</Form.Label>
                                <div className="input-group">
                                    <Form.Control
                                        type="text"
                                        value={selectedVehicleModel}
                                        placeholder="Click 'Select' to choose vehicle"
                                        readOnly
                                    />
                                    <Button
                                        variant="primary"
                                        onClick={() => void openVehicleModal()}
                                    >
                                        Select
                                    </Button>
                                </div>
                            </Form.Group>
                        </Col>
                    </Row>
                );
            case STEPS.SUMMARY:
                return (
                    <Row>
                        <Col md={6}>
                            <Form.Group className="form-group">
                                <Form.Label>User</Form.Label>
                                <Form.Control readOnly value={dbUser?.name ?? 'Loading...'} />
                            </Form.Group>
                            <Form.Group className="form-group">
                                <Form.Label>Vehicle</Form.Label>
                                <Form.Control readOnly value={selectedVehicleModel} />
                            </Form.Group>
                        </Col>
                        <Col md={6}>
                            <Form.Group className="form-group">
                                <Form.Label>Start Date</Form.Label>
                                <Form.Control readOnly value={new Date(reservation.startDate).toLocaleString()} />
                            </Form.Group>
                            <Form.Group className="form-group">
                                <Form.Label>End Date</Form.Label>
                                <Form.Control readOnly value={new Date(reservation.endDate).toLocaleString()} />
                            </Form.Group>
                        </Col>
                    </Row>
                );
            default:
                return null;
        }
    };


    if (isLoading) {
        return (
            <div className="text-center mt-5">
                <Spinner animation="border" />
                <p>Loading reservation form...</p>
            </div>
        );
    }

    return (
        <>
            <VisualStepper />

            <Form>
                {renderStepContent()}
            </Form>

            <div className="mt-4 pt-4 border-top d-flex justify-content-between">
                <div>
                    {currentStep > firstStep && (
                        <Button
                            variant="secondary"
                            className="filter-button"
                            onClick={handleBack}
                        >
                            Back
                        </Button>
                    )}
                </div>

                <div>
                    {currentStep === STEPS.SUMMARY ? (
                        <Button
                            variant="success"
                            className="btn-success"
                            onClick={() => void handleSubmit()}
                        >
                            Confirm Reservation
                        </Button>
                    ) : (
                        <Button
                            variant="primary"
                            className="add-button"
                            onClick={handleNext}
                        >
                            Next
                        </Button>
                    )}
                </div>
            </div>

            <Modal show={showVehicleModal} onHide={() => setShowVehicleModal(false)} size="xl">
                <Modal.Header closeButton>
                    <Modal.Title>Select an Available Vehicle</Modal.Title>
                </Modal.Header>
                <Modal.Body style={{ maxHeight: '70vh', overflowY: 'auto' }}>
                    <Form.Group className="form-group" controlId="vehicleSearch">
                        <Form.Control
                            type="text"
                            placeholder="Search by model or brand"
                            value={vehicleSearch}
                            onChange={e => setVehicleSearch(e.target.value)}
                            autoFocus
                        />
                    </Form.Group>
                    {availableVehicles.length > 0 ? (
                        <div className="table-wrapper">
                            <Table striped bordered hover responsive className="reservation-table">
                                <thead>
                                <tr>
                                    <th>Model</th>
                                    <th>Brand</th>
                                    <th>Year</th>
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
                                        <td>{v.carModelDetails.engineType}</td>
                                        <td>{v.carModelDetails.transmissionType}</td>
                                        <td>{v.carModelDetails.costPerDay}</td>
                                        <td className="action-cell">
                                            <Button
                                                size="sm"
                                                variant="success"
                                                onClick={() => {
                                                    setReservation(prev => ({ ...prev, vehicleId: v.vehicleId }));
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
                        </div>
                    ) : (
                        <p className="text-center">No vehicles available for the selected time period.</p>
                    )}
                </Modal.Body>
            </Modal>
        </>
    );
};

export default HomepageReservationForm;