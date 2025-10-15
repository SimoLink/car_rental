import React, { useEffect, useState } from 'react';
import {Button, ListGroup, Row, Col, Modal, Form, Table} from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import '../style/list.css';
import Pagination from "../components/Pagination.tsx";
import API from "../service/API.ts";
import { Reservation, User, VehicleInt } from '../utils/interfaces.ts';
import { toast } from 'react-toastify';
import {PiTrash} from "react-icons/pi";
import {useUser} from "./UserContext.tsx";

const ReservationList: React.FC = () => {
    const [reservations, setReservations] = useState<Reservation[]>([]);
    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();
    const [vehicleId, setVehicleId] = useState<number | null>(null);
    const [userId, setUserId] = useState<string | null>(null);
    const [showFilter, setShowFilter] = useState(false);
    const { dbUser, isLoading: isUserLoading } = useUser();

    const [showUserModal, setShowUserModal] = useState(false);
    const [allUsers, setAllUsers] = useState<User[]>([]);
    const [selectedUser, setSelectedUser] = useState<string>('');
    const [userSearch, setUserSearch] = useState('');

    const [showVehicleModal, setShowVehicleModal] = useState(false);
    const [allVehicles, setAllVehicles] = useState<VehicleInt[]>([]);
    const [vehicleSearch, setVehicleSearch] = useState('');
    const [selectedVehicleIdentifier, setSelectedVehicleIdentifier] = useState('');

    const userRole = dbUser?.role;
    const canDelete = userRole === "STAFF" || userRole === "MANAGER" || userRole === "CUSTOMER";
    const canCreate = userRole === "STAFF"  || userRole === "CUSTOMER";
    const isManagerOrStaff = userRole === "MANAGER" || userRole === "STAFF";

    useEffect(() => {
        if (dbUser && !isManagerOrStaff && dbUser.id) {
            setUserId(dbUser.id);
        }
    }, [dbUser, isManagerOrStaff]);


    const handleDelete = async (id: number) => {
        if (!window.confirm(`Are you sure you want to delete reservation #${id}?`)) return;
        try {
            await API.deleteReservation(id);
            setReservations((prev) => prev.filter((r) => r.reservationId !== id));
            toast.success(`Reservation #${id} deleted.`);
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

    useEffect(() => {
        if (isUserLoading && !userId) return;

        const fetchReservations = async () => {
            setLoading(true);
            try {
                const data = await API.getAllReservations(currentPage - 1, 10, userId, vehicleId);
                if (!data) return;
                setReservations(data);
                setLoading(false);
                setTotalPages(2);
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

        void fetchReservations();
    }, [currentPage, userId, vehicleId, isUserLoading]);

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
        try {
            const vehicles = await API.getAllVehicles(0, 100, null, '', '', 'licensePlate', 'ASC');
            if (vehicles) {
                setAllVehicles(vehicles);
            }
            setShowVehicleModal(true);
        } catch (error) {
            console.error("Failed to load vehicles:", error);
            toast.error("Failed to load vehicle list.");
        }
    };

    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };

    return (
        <div>
            <div className="d-flex justify-content-between align-items-center">
                <h1>{isManagerOrStaff ? "All Reservations" : "My Reservations"}</h1>
                {canCreate && <Button className='add-button' onClick={() => navigate('new')}>
                    Add Reservation
                </Button> }
            </div>
            <div className="filter-container">
                {isManagerOrStaff && ( <Button className='filter-button' onClick={() => setShowFilter(true)}>Filters</Button> )}
            </div>
            <div className="document-list">
                <ListGroup className="document-list-item">
                    <ListGroup.Item className="document-list-item-header">
                        <Row>
                            <Col md={1}>ReservationID</Col>
                            <Col md={1}>Start Date</Col>
                            <Col md={1}>End Date</Col>
                            <Col md={1}>VehicleID</Col>
                            {isManagerOrStaff && <Col md={1}>UserID</Col>}
                            <Col md={1}>Status</Col>
                            <Col md={1}></Col>
                        </Row>
                    </ListGroup.Item>

                    {reservations.length > 0 && reservations.map((res) => (
                        <ListGroup.Item
                            key={res.reservationId}
                            onClick={() => navigate(`/ui/reservations/${res.reservationId}`)}
                        >
                            <Row>
                                <Col md={1}>{res.reservationId}</Col>
                                <Col md={1}>{res.startDate.slice(0, 10)}</Col>
                                <Col md={1}>{res.endDate.slice(0, 10)}</Col>
                                <Col md={1}>{res.vehicleId}</Col>
                                {isManagerOrStaff && <Col md={1}>{res.userId}</Col>}
                                <Col md={1}>{res.status}</Col>
                                <Col md={1} className='fileicon' role="button">
                                <span className='filesymbol' role="button" onClick={async (e) => {
                                    e.stopPropagation();
                                    await handleDelete(res.reservationId);
                                }}>
                                    {canDelete && <PiTrash size={22}></PiTrash> }
                                </span>
                                </Col>
                            </Row>
                        </ListGroup.Item>
                    ))}

                    <ListGroup.Item className="document-list-empty" hidden={!loading && reservations.length > 0}>
                        <Row>
                            <Col className="text-center" md={12}>
                                {loading ? "Loading reservations..." : "No reservation found."}
                            </Col>
                        </Row>
                    </ListGroup.Item>
                </ListGroup>

                <Modal show={showFilter} onHide={() => setShowFilter(false)}>
                    <Modal.Header closeButton>
                        <Modal.Title>Filters</Modal.Title>
                    </Modal.Header>
                    <Modal.Body>
                        <Form>
                                <Form.Group className="mb-3">
                                    <Form.Label>User</Form.Label>
                                    <div className="input-group">
                                        <Form.Control
                                            type="text"
                                            placeholder="Click 'Select' to choose user"
                                            value={selectedUser}
                                            readOnly
                                        />
                                        <Button variant="primary" onClick={openUserModal}>Select</Button>
                                    </div>
                                </Form.Group>
                            <Form.Group className="mb-3">
                                <Form.Label>Vehicle</Form.Label>
                                <div className="input-group">
                                    <Form.Control
                                        type="text"
                                        placeholder="Click 'Select' to choose a vehicle"
                                        readOnly
                                        value={selectedVehicleIdentifier}
                                    />
                                    <Button variant="primary" onClick={openVehicleModal}>Select</Button>
                                </div>
                            </Form.Group>
                        </Form>
                    </Modal.Body>
                    <Modal.Footer>
                        <Button variant="info" onClick={() => {
                            if (isManagerOrStaff) {
                                setUserId(null);
                                setSelectedUser('');
                            }
                            setVehicleId(null);
                            setSelectedVehicleIdentifier('');
                        }}>
                            Clear
                        </Button>
                        <Button variant="outline-warning" onClick={() => setShowFilter(false)}>
                            Apply
                        </Button>
                    </Modal.Footer>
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
                                                    setUserId(user.id!);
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
                <Modal show={showVehicleModal} onHide={() => setShowVehicleModal(false)} size="lg">
                    <Modal.Header closeButton>
                        <Modal.Title>Select a Vehicle</Modal.Title>
                    </Modal.Header>
                    <Modal.Body style={{ maxHeight: '70vh', overflowY: 'auto' }}>
                        <Form.Group className="mb-3">
                            <Form.Control
                                type="text"
                                placeholder="Search by license plate or model..."
                                value={vehicleSearch}
                                onChange={e => setVehicleSearch(e.target.value)}
                                autoFocus
                            />
                        </Form.Group>
                        <Table striped bordered hover responsive>
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>License Plate</th>
                                <th>Model</th>
                                <th>Status</th>
                                <th></th>
                            </tr>
                            </thead>
                            <tbody>
                            {allVehicles && allVehicles
                                .filter(v =>
                                    v.licensePlate.toLowerCase().includes(vehicleSearch.toLowerCase()) ||
                                    v.carModel.toLowerCase().includes(vehicleSearch.toLowerCase())
                                )
                                .map(vehicle => (
                                    <tr key={vehicle.vehicleId}>
                                        <td>{vehicle.vehicleId}</td>
                                        <td>{vehicle.licensePlate}</td>
                                        <td>{vehicle.carModel}</td>
                                        <td>{vehicle.status}</td>
                                        <td>
                                            <Button
                                                size="sm"
                                                variant="success"
                                                onClick={() => {
                                                    setVehicleId(vehicle.vehicleId);
                                                    setSelectedVehicleIdentifier(`ID: ${vehicle.vehicleId} - ${vehicle.licensePlate}`);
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
                    </Modal.Body>
                </Modal>

                <Pagination
                    currentPage={currentPage}
                    handlePageChange={handlePageChange}
                    totalPages={totalPages}
                />
            </div>
        </div>
    );
};

export default ReservationList;