import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Form, Button, Row, Col, Modal, Table } from 'react-bootstrap';
import { Reservation, VehicleWithDetails, User } from '../utils/interfaces.ts';
import API from '../service/API.ts';
import { toast } from 'react-toastify';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import { LiaCheckCircle } from 'react-icons/lia';
import '../style/form.css';
import { useUser } from "./UserContext.tsx";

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

    const [reservation, setReservation] = useState<Reservation>({
        reservationId: 0,
        startDate: '',
        endDate: '',
        vehicleId: 0,
        userId: '',
        status: 'CONFIRMED'
    });

    const userRole = dbUser?.role;
    const isManagerOrStaff = userRole === "MANAGER" || userRole === "STAFF";

    useEffect(() => {
        if (dbUser && !isManagerOrStaff && dbUser.id) {
            setReservation(prev => ({ ...prev, userId: dbUser.id! }));
        }
    }, [dbUser, isManagerOrStaff]);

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
            if (field === 'startDate' || field === 'endDate') {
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

    if (isLoading) {
        return <div className="form-container"><p>Loading reservation form...</p></div>;
    }

    return (
        <div className="form-container">
            <h2 className="form-container-title">
                <HiArrowUturnLeft className="back-button" onClick={() => navigate(-1)} />
                New Reservation
                <LiaCheckCircle className="save-button-icon" onClick={() => void handleSubmit()} />
            </h2>
            <Form>
                <Row>
                    <Col md={4}>
                        {isManagerOrStaff && (
                            <Form.Group className="mb-3">
                                <Form.Label>User</Form.Label>
                                <div className="input-group">
                                    <Form.Control
                                        type="text"
                                        value={selectedUser}
                                        placeholder="Click 'Select' to choose user"
                                        readOnly
                                    />
                                    <Button variant="primary" onClick={openUserModal}>Select</Button>
                                </div>
                            </Form.Group>
                        )}

                        <Form.Group className="mb-3">
                            <Form.Label>Vehicle</Form.Label>
                            <div className="input-group">
                                <Form.Control
                                    type="text"
                                    value={selectedVehicleModel}
                                    placeholder={isDateRangeValid ? "Click 'Select' to choose vehicle" : "Select dates first"}
                                    readOnly
                                />
                                <Button
                                    variant="primary"
                                    onClick={openVehicleModal}
                                    disabled={!isDateRangeValid}
                                >
                                    Select
                                </Button>
                            </div>
                            {!isDateRangeValid && (
                                <Form.Text className="text-muted">
                                    Please select a valid start and end date to enable vehicle selection.
                                </Form.Text>
                            )}
                        </Form.Group>
                    </Col>
                    <Col md={4}>
                        <Form.Group className="mb-3">
                            <Form.Label>Start Date</Form.Label>
                            <Form.Control
                                type="datetime-local"
                                value={reservation.startDate}
                                min={new Date().toISOString().slice(0, 16)}
                                onChange={(e) => handleChange("startDate", e.target.value)}
                            />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>End Date</Form.Label>
                            <Form.Control
                                type="datetime-local"
                                value={reservation.endDate}
                                min={reservation.startDate || new Date().toISOString().slice(0, 16)}
                                onChange={(e) => handleChange("endDate", e.target.value)}
                            />
                        </Form.Group>
                    </Col>
                </Row>
            </Form>

            <Modal show={showVehicleModal} onHide={() => setShowVehicleModal(false)} size="xl">
                <Modal.Header closeButton>
                    <Modal.Title>Select an Available Vehicle</Modal.Title>
                </Modal.Header>
                <Modal.Body style={{ maxHeight: '70vh', overflowY: 'auto' }}>
                    {availableVehicles.length > 0 ? (
                        <>
                            <Form.Group className="mb-3" controlId="vehicleSearch">
                                <Form.Control
                                    type="text"
                                    placeholder="Search by model or brand"
                                    value={vehicleSearch}
                                    onChange={e => setVehicleSearch(e.target.value)}
                                    autoFocus
                                />
                            </Form.Group>
                            <Table striped bordered hover responsive>
                                <thead>
                                <tr>
                                    <th>Model</th>
                                    <th>Brand</th>
                                    <th>Year</th>
                                    <th>Engine</th>
                                    <th>Transmission</th>
                                    <th>Seats</th>
                                    <th>Doors</th>
                                    <th>Air Conditioning</th>
                                    <th>Infotainment</th>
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
                                        <td>{v.carModelDetails.seatingCapacity}</td>
                                        <td>{v.carModelDetails.numberOfDoors}</td>
                                        <td>{v.carModelDetails.airConditioning ? '✅' : '❌'}</td>
                                        <td>{v.carModelDetails.infotainmentOptions.join(", ")}</td>
                                        <td>{v.carModelDetails.costPerDay}</td>
                                        <td>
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
                        </>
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
                    <Form.Group className="mb-3" controlId="userSearch">
                        <Form.Control
                            type="text"
                            placeholder="Search by name or email"
                            value={userSearch}
                            onChange={e => setUserSearch(e.target.value)}
                            autoFocus
                        />
                    </Form.Group>

                    <Table striped bordered hover responsive>
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Name</th>
                            <th>Email</th>
                            <th>Phone</th>
                            <th>Address</th>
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
                                    <td>{user.id}</td>
                                    <td>{user.name}</td>
                                    <td>{user.email}</td>
                                    <td>{user.phoneNumber}</td>
                                    <td>{user.address}</td>
                                    <td>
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
                </Modal.Body>
            </Modal>

        </div>
    );
};

export default AddReservation;