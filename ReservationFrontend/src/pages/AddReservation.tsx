import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Form, Button, Row, Col, Modal, Table, Spinner } from 'react-bootstrap';
import { Reservation, VehicleWithDetails, User } from '../utils/interfaces.ts';
import API from '../service/API.ts';
import { toast } from 'react-toastify';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import '../style/form.css';
import '../style/list.css';
import '../style/steps.css';
import { useUser } from "./UserContext.tsx";

const STEPS = {
    USER: 1,
    DATES: 2,
    VEHICLE: 3,
    SUMMARY: 4
};

const getSafeDefaultStartDate = () => {
    const startDate = new Date(Date.now() + 15 * 60000);
    const local = new Date(startDate.getTime() - startDate.getTimezoneOffset() * 60000);
    return local.toISOString().slice(0, 16);
};

const AddReservation: React.FC = () => {
    const navigate = useNavigate();
    const { dbUser, isLoading } = useUser();

    const [showVehicleModal, setShowVehicleModal] = useState(false);
    const [availableVehicles, setAvailableVehicles] = useState<VehicleWithDetails[]>([]);
    const [selectedVehicleModel, setSelectedVehicleModel] = useState<string>('');
    const [showUserModal, setShowUserModal] = useState(false);
    const [allUsers, setAllUsers] = useState<User[]>([]);
    const [selectedUser, setSelectedUser] = useState<string>('');
    const [userSearch, setUserSearch] = useState('');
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

    const [currentStep, setCurrentStep] = useState(STEPS.USER);

    const userRole = dbUser?.role;
    const isManagerOrStaff = userRole === "MANAGER" || userRole === "STAFF";
    const firstStep = isManagerOrStaff ? STEPS.USER : STEPS.DATES;

    useEffect(() => {
        if (dbUser && !isLoading) {
            if (!isManagerOrStaff && dbUser.id) {
                setReservation(prev => ({ ...prev, userId: dbUser.id! }));
                setSelectedUser(dbUser.name);
                setCurrentStep(STEPS.DATES);
            } else {
                setCurrentStep(STEPS.USER);
            }
        }
    }, [dbUser, isManagerOrStaff, isLoading]);


    const [reservation, setReservation] = useState<Reservation>({
        reservationId: 0,
        startDate: '',
        endDate: '',
        vehicleId: 0,
        userId: 0,
        status: 'CONFIRMED'
    });

    const givenName = user?.principal?.attributes?.given_name || "";
    const isManagerOrStaff = givenName === "Manager" || givenName === "Staff";

    useEffect(() => {
        if (user && !isManagerOrStaff && user.principal?.subject) {
            setReservation(prev => ({ ...prev, userId: 2 }));
            //setReservation(prev => ({ ...prev, userId: user.principal.subject }));
        }
    }, [user, isManagerOrStaff]);

    const openUserModal = async () => {
        try {
            const users = await API.getAllCustomers();
            setAllUsers(users);
            setShowUserModal(true);
        } catch (error: unknown) {
            if (error instanceof Error) {
                toast.error(error.message);
            } else {
                toast.error("Unknown error");
            }
        }
    };

    const openVehicleModal = async () => {
        if (!reservation.startDate || !reservation.endDate || new Date(reservation.endDate) <= new Date(reservation.startDate)) {
            toast.error("Please select a valid start and end date first.");
            return;
        }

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
            console.log("Submitting reservation:", reservation);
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
            case STEPS.USER:
                if (!reservation.userId) {
                    toast.error("Please select a user to continue.");
                    return;
                }
                break;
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
            ...(isManagerOrStaff ? [{ name: 'User', step: STEPS.USER }] : []),
            { name: 'Dates', step: STEPS.DATES },
            { name: 'Vehicle', step: STEPS.VEHICLE },
            { name: 'Summary', step: STEPS.SUMMARY }
        ];

        return (
            <div className="stepper-wrapper">
                {steps.map(({ name, step }) => {
                    const isActive = currentStep === step;
                    const isComplete = currentStep > step;
                    let className = 'stepper-item';
                    if (isActive) className += ' active';
                    if (isComplete) className += ' complete';

                    return (
                        <div key={step} className={className}>
                            <div className="step-counter">
                                {isComplete ? '✓' : (step - (isManagerOrStaff ? 0 : 1))}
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
            case STEPS.USER:
                return (
                    <Row>
                        <Col md={6}>
                            <Form.Group className="form-group">
                                <Form.Label>User</Form.Label>
                                <div className="input-group">
                                    <Form.Control
                                        type="text"
                                        value={selectedUser}
                                        placeholder="Click 'Select' to choose user"
                                        readOnly
                                    />
                                    <Button variant="primary" onClick={() => void openUserModal()}>Select</Button>
                                </div>
                            </Form.Group>
                        </Col>
                    </Row>
                );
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
                                <Form.Control readOnly value={selectedUser} />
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
            <div className="layout-container text-center mt-5">
                <Spinner animation="border" />
                <p>Loading reservation form...</p>
            </div>
        );
    }

    return (
        <div className="form-container">

            <div className="form-container-title" style={{ borderBottom: 'none', paddingBottom: '0', marginBottom: '0' }}>
                <div className="form-title-left">
                    <HiArrowUturnLeft className="back-button" onClick={() => navigate(-1)} />
                    <h2>New Reservation</h2>
                </div>
            </div>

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

            <Modal show={showUserModal} onHide={() => setShowUserModal(false)} size="lg">
                <Modal.Header closeButton>
                    <Modal.Title>Select a User</Modal.Title>
                </Modal.Header>
                <Modal.Body style={{ maxHeight: '70vh', overflowY: 'auto' }}>
                    <Form.Group className="form-group" controlId="userSearch">
                        <Form.Control
                            type="text"
                            placeholder="Search by name or email"
                            value={userSearch}
                            onChange={e => setUserSearch(e.target.value)}
                            autoFocus
                        />
                    </Form.Group>
                    <div className="table-wrapper">
                        <Table striped bordered hover responsive className="reservation-table">
                            <thead>
                            <tr>
                                <th>Name</th>
                                <th>Email</th>
                                <th>Phone</th>
                                <th></th>
                            </tr>
                            </thead>
                            <tbody>
                            {allUsers.filter(user =>
                                user.name.toLowerCase().includes(userSearch.toLowerCase()) ||
                                user.email.toLowerCase().includes(userSearch.toLowerCase())
                            ).map((user) => (
                                user.id && (
                                    <tr key={user.id}>
                                        <td>{user.name}</td>
                                        <td>{user.email}</td>
                                        <td>{user.phoneNumber}</td>
                                        <td className="action-cell">
                                            <Button
                                                size="sm"
                                                variant="success"
                                                onClick={() => {
                                                    setReservation(prev => ({ ...prev, userId: user.id! }));
                                                    setSelectedUser(`${user.name} (${user.email})`);
                                                    setShowUserModal(false);
                                                }}
                                            >
                                                Select
                                            </Button>
                                        </td>
                                    </tr>
                                )
                            ))}
                            </tbody>
                        </Table>
                    </div>
                </Modal.Body>
            </Modal>
        </div>
    );
};

export default AddReservation;