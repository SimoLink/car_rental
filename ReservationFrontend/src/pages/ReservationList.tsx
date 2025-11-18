import React, { useEffect, useState } from 'react';
import { Button, Row, Col, Modal, Form, Table, InputGroup } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import '../style/list.css';
import Pagination from "../components/Pagination.tsx";
import API from "../service/API.ts";
import { Reservation, User, VehicleInt } from '../utils/interfaces.ts';
import { toast } from 'react-toastify';
import { PiTrash } from "react-icons/pi";
import { useUser } from "./UserContext.tsx";
import Select from "react-select";

const ReservationList: React.FC = () => {
    const [reservations, setReservations] = useState<Reservation[]>([]);
    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();
    const [showDeleteModal, setShowDeleteModal] = useState(false);
    const [reservationToDelete, setReservationToDelete] = useState<number | null>(null);
    const [deleteReason, setDeleteReason] = useState('');
    const [searchId, setSearchId] = useState('');
    const [isSearching, setIsSearching] = useState(false);
    const [vehicleId, setVehicleId] = useState<number | null>(null);
    const [userId, setUserId] = useState<string | null>(null);
    const [startDate, setStartDate] = useState('');
    const [endDate, setEndDate] = useState('');
    const [showFilter, setShowFilter] = useState(false);

    const [showSort, setShowSort] = useState(false);
    const [keySort, setKeySort] = useState({ value: 'startDate', label: 'Start Date' });
    const [sortOrder, setSortOrder] = useState({ value: 'DESC', label: 'Descending' });

    const [sortBy, setSortBy] = useState('startDate');
    const [sortDirection, setSortDirection] = useState('DESC');

    const { dbUser, isLoading: isUserLoading } = useUser();

    const [showUserModal, setShowUserModal] = useState(false);
    const [allUsers, setAllUsers] = useState<User[]>([]);
    const [selectedUser, setSelectedUser] = useState<string>('');
    const [userSearch, setUserSearch] = useState('');

    const [showVehicleModal, setShowVehicleModal] = useState(false);
    const [allVehicles, setAllVehicles] = useState<VehicleInt[]>([]);
    const [vehicleSearch, setVehicleSearch] = useState('');
    const [selectedVehicleIdentifier, setSelectedVehicleIdentifier] = useState('');
    const PAGE_SIZE = 10;
    const userRole = dbUser?.role;
    const canDelete = userRole === "STAFF" || userRole === "MANAGER" || userRole === "CUSTOMER";
    const canCreate = userRole === "STAFF" || userRole === "CUSTOMER";
    const isManagerOrStaff = userRole === "MANAGER" || userRole === "STAFF";

    const handleSearchById = async () => {
        if (!searchId.trim()) {
            toast.warn("Please enter a Reservation ID.");
            return;
        }

        const reservationId = parseInt(searchId, 10);
        if (isNaN(reservationId)) {
            toast.error("Please enter a valid number for the ID.");
            return;
        }

        setIsSearching(true);
        try {
            const reservation = await API.getReservationById(reservationId);
            if (reservation) {
                navigate(`/ui/reservations/${reservationId}`);
            } else {
                toast.info(`Reservation with ID ${reservationId} not found.`);
            }
        } catch (error: any) {
            toast.error(error.message || "An error occurred during the search.");
        } finally {
            setIsSearching(false);
        }
    };

    useEffect(() => {
        if (dbUser && !isManagerOrStaff && dbUser.id) {
            setUserId(dbUser.id);
        }
    }, [dbUser, isManagerOrStaff]);


    const openDeleteModal = (id: number) => {
        setReservationToDelete(id);
        setDeleteReason('');
        setShowDeleteModal(true);
    };

    const handleConfirmDelete = async () => {
        if (reservationToDelete === null) return;

        try {
            await API.deleteReservation(reservationToDelete, deleteReason);

            setReservations((prev) => prev.filter((r) => r.reservationId !== reservationToDelete));
            toast.success(`Reservation #${reservationToDelete} deleted.`);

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
        } finally {
            setShowDeleteModal(false);
            setReservationToDelete(null);
            setDeleteReason('');
        }
    };

    useEffect(() => {
        if (isUserLoading && !userId) return;

        const fetchReservations = async () => {
            setLoading(true);
            try {
                const formattedStartDate = startDate ? `${startDate}T00:00:00` : null;
                const formattedEndDate = endDate ? `${endDate}T23:59:59` : null;
                const effectiveUserId = isManagerOrStaff ? userId : dbUser?.id;

                const data = await API.getAllReservations(
                    currentPage - 1,
                    PAGE_SIZE,
                    sortBy,
                    sortDirection,
                    effectiveUserId,
                    vehicleId,
                    formattedStartDate,
                    formattedEndDate
                );

                if (data && data.length > 0) {
                    setReservations(data);

                    if (data.length < PAGE_SIZE) {
                        setTotalPages(currentPage);
                    } else {
                        setTotalPages(currentPage + 1);
                    }

                } else {
                    setReservations([]);
                    setTotalPages(currentPage);
                }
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
                setReservations([]);
                setTotalPages(currentPage);
            } finally {
                setLoading(false);
            }
        };

        void fetchReservations();
    }, [currentPage, userId, vehicleId, isUserLoading, sortBy, sortDirection, startDate, endDate, isManagerOrStaff, dbUser?.id]);

    const handleKeySortChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) setKeySort(selectedOption);
    };

    const handleSortOrderChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) setSortOrder(selectedOption);
    };

    const applySort = () => {
        setSortBy(keySort.value);
        setSortDirection(sortOrder.value);
        setShowSort(false);
        setCurrentPage(1);
    };

    const clearSort = () => {
        setKeySort({ value: 'startDate', label: 'Start Date' });
        setSortOrder({ value: 'DESC', label: 'Descending' });
        setSortBy('startDate');
        setSortDirection('DESC');
        setShowSort(false);
        setCurrentPage(1);
    };

    const openUserModal = async () => {
        try {
            const users = await API.getAllCustomers();
            setAllUsers(users || []);
            setShowUserModal(true);
        } catch (error: unknown) {
            if (error instanceof Error) {
                toast.error(`Failed to load users: ${error.message}`);
            } else {
                toast.error("Unknown error fetching users");
            }
        }
    };

    const openVehicleModal = async () => {
        try {
            const vehicles = await API.getAllVehicles(0, 100, null, '', '', 'licensePlate', 'ASC');
            if (vehicles) {
                setAllVehicles(vehicles);
            } else {
                setAllVehicles([]);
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

    const clearFilters = () => {
        if (isManagerOrStaff) {
            setUserId(null);
            setSelectedUser('');
        }
        setVehicleId(null);
        setSelectedVehicleIdentifier('');
        setStartDate('');
        setEndDate('');
    };

    const applyFilters = () => {
        if (startDate && endDate && new Date(startDate) > new Date(endDate)) {
            toast.error("Start date cannot be after end date.");
            return;
        }
        setShowFilter(false);
        setCurrentPage(1);
    };

    return (
        <div className="layout-container">
            <div className="layout-container-title">
                <h1>{isManagerOrStaff ? "All Reservations" : "My Reservations"}</h1>
                {canCreate && <Button className='add-button' onClick={() => navigate('new')}>Add Reservation</Button>}
            </div>

            <div className="controls-container">
                {isManagerOrStaff && (
                    <div className="search-bar">
                        <InputGroup>
                            <Form.Control
                                type="number"
                                placeholder="Search by Reservation ID"
                                value={searchId}
                                onChange={(e) => setSearchId(e.target.value)}
                                onKeyDown={(e) => { if (e.key === 'Enter') void handleSearchById(); }}
                            />
                            <Button variant="primary" onClick={() => void handleSearchById()} disabled={isSearching}>
                                {isSearching ? 'Searching...' : 'Search'}
                            </Button>
                        </InputGroup>
                    </div>
                )}
                <div style={{ flexGrow: 1 }}></div>
                <div className="filter-buttons">
                    <Button className='filter-button' onClick={() => setShowFilter(true)}>Filters</Button>
                    <Button className='filter-button' onClick={() => setShowSort(true)}>Sort</Button>
                </div>
            </div>

            <div className="table-wrapper">
                <Table hover className="reservation-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Start Date</th>
                        <th>End Date</th>
                        <th>VehicleID</th>
                        {isManagerOrStaff && <th>UserID</th>}
                        <th>Status</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    {loading && (
                        <tr>
                            <td colSpan={isManagerOrStaff ? 7 : 6} className="text-center">
                                Loading reservations...
                            </td>
                        </tr>
                    )}

                    {!loading && reservations.length === 0 && (
                        <tr>
                            <td colSpan={isManagerOrStaff ? 7 : 6} className="text-center document-list-empty">
                                No reservation found.
                            </td>
                        </tr>
                    )}

                    {!loading && reservations.length > 0 && reservations.map((res) => (
                        <tr key={res.reservationId} onClick={() => navigate(`/ui/reservations/${res.reservationId}`)} style={{ cursor: 'pointer' }}>
                            <td>{res.reservationId}</td>
                            <td>{new Date(res.startDate).toLocaleDateString()}</td>
                            <td>{new Date(res.endDate).toLocaleDateString()}</td>
                            <td>{res.vehicleId}</td>
                            {isManagerOrStaff && (
                                <td title={res.userId}>
                                    {res.userId.substring(0, 8)}...
                                </td>
                            )}
                            <td>
                                <span className={`status-badge status-${res.status?.toLowerCase()}`}>
                                    {res.status}
                                </span>
                            </td>
                            <td className="action-cell">
                                {canDelete && (
                                    <Button
                                        variant="outline-danger"
                                        size="sm"
                                        className="delete-button"
                                        onClick={(e) => {
                                            e.stopPropagation();
                                            openDeleteModal(res.reservationId);
                                        }}
                                        title={`Delete reservation #${res.reservationId}`}
                                    >
                                        <PiTrash size={18} />
                                    </Button>
                                )}
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </Table>
            </div>

            <Pagination currentPage={currentPage} handlePageChange={handlePageChange} totalPages={totalPages} />

            <Modal show={showFilter} onHide={() => setShowFilter(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Filters</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        {isManagerOrStaff && (
                            <Form.Group className="mb-3">
                                <Form.Label>User</Form.Label>
                                <InputGroup>
                                    <Form.Control
                                        type="text"
                                        value={selectedUser}
                                        readOnly
                                        placeholder="Select a user"
                                    />
                                    <Button variant="primary" onClick={openUserModal}>
                                        Select
                                    </Button>
                                </InputGroup>
                            </Form.Group>
                        )}
                        <Form.Group className="mb-3">
                            <Form.Label>Vehicle</Form.Label>
                            <InputGroup>
                                <Form.Control
                                    type="text"
                                    value={selectedVehicleIdentifier}
                                    readOnly
                                    placeholder="Select a vehicle"
                                />
                                <Button variant="primary" onClick={openVehicleModal}>
                                    Select
                                </Button>
                            </InputGroup>
                        </Form.Group>

                        <Row>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Label>Start Date From</Form.Label>
                                    <Form.Control
                                        type="date"
                                        value={startDate}
                                        onChange={(e) => setStartDate(e.target.value)}
                                        max={endDate || undefined}
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Label>End Date To</Form.Label>
                                    <Form.Control
                                        type="date"
                                        value={endDate}
                                        onChange={(e) => setEndDate(e.target.value)}
                                        min={startDate || undefined}
                                    />
                                </Form.Group>
                            </Col>
                        </Row>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={() => {
                        clearFilters();
                    }}>
                        Clear
                    </Button>
                    <Button variant="primary" onClick={applyFilters}>
                        Apply
                    </Button>
                </Modal.Footer>
            </Modal>

            <Modal show={showSort} onHide={() => setShowSort(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Sort Reservations</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Label>Sort By</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                options={[
                                    { value: 'id', label: 'ID' },
                                    { value: 'startDate', label: 'Start Date' },
                                    { value: 'endDate', label: 'End Date' },
                                    { value: 'vehicleId', label: 'Vehicle ID' },
                                    { value: 'userId', label: 'User ID' },
                                    { value: 'status', label: 'Status' }
                                ]}
                                value={keySort.value ? keySort : null}
                                onChange={handleKeySortChange}
                                placeholder="Select field..."
                                isClearable

                                menuPortalTarget={document.body}
                                styles={{ menuPortal: (base) => ({ ...base, zIndex: 9999 }) }}
                            />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Order</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                options={[
                                    { value: 'ASC', label: 'Ascending' },
                                    { value: 'DESC', label: 'Descending' },
                                ]}
                                value={sortOrder.value ? sortOrder : null}
                                onChange={handleSortOrderChange}
                                placeholder="Select order..."
                                isClearable
                            />
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={clearSort}>Clear</Button>
                    <Button variant="primary" onClick={applySort}>Apply</Button>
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
                                    <td title={user.id}>{user.id}</td>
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
            <Modal show={showDeleteModal} onHide={() => setShowDeleteModal(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Delete Reservation #{reservationToDelete}</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <p>Are you sure you want to delete this reservation? This action cannot be undone.</p>
                    <Form.Group className="mb-3">
                        <Form.Label>Reason (Optional)</Form.Label>
                        <Form.Control
                            as="textarea"
                            rows={3}
                            value={deleteReason}
                            onChange={(e) => setDeleteReason(e.target.value)}
                            placeholder="Enter a reason for cancellation (optional, will be emailed to the user)"
                        />
                    </Form.Group>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={() => setShowDeleteModal(false)}>
                        Cancel
                    </Button>
                    <Button variant="danger" onClick={() => void handleConfirmDelete()}>
                        Confirm Delete
                    </Button>
                </Modal.Footer>
            </Modal>
        </div>
    );
};

export default ReservationList;

