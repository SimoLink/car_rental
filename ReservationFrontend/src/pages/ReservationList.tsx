import React, { useEffect, useState } from 'react';
import {Button, ListGroup, Row, Col, Modal, Form} from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import '../style/list.css';
import Pagination from "../components/Pagination.tsx";
import API from "../service/API.ts";
import { Reservation } from '../utils/interfaces.ts';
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
    const [userId, setUserId] = useState<number | null>(null);
    const [showFilter, setShowFilter] = useState(false);
    const { dbUser } = useUser();

    const userRole = dbUser?.role;
    const canDelete = userRole === "STAFF" || userRole === "MANAGER" || userRole === "CUSTOMER";
    const canCreate = userRole === "STAFF"  || userRole === "CUSTOMER";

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
    }, [currentPage, userId, vehicleId]);

    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };

    return (
        <div>
            <div className="d-flex justify-content-between align-items-center">
                <h1>Reservations</h1>
                {canCreate && <Button className='add-button' onClick={() => navigate('new')}>
                    Add Reservation
                </Button> }
            </div>
            <div className="filter-container">
            <Button className='filter-button' onClick={() => setShowFilter(true)}>Filters</Button>
            </div>
            <div className="document-list">
                <ListGroup className="document-list-item">
                    <ListGroup.Item className="document-list-item-header">
                        <Row>
                            <Col md={1}>ReservationID</Col>
                            <Col md={1}>Start Date</Col>
                            <Col md={1}>End Date</Col>
                            <Col md={1}>VehicleID</Col>
                            <Col md={1}>UserID</Col>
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
                                <Col md={1}>{res.userId}</Col>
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
                                <Form.Label>User ID</Form.Label>
                                <Form.Control
                                    type="number"
                                    placeholder="Enter user ID"
                                    value={userId ?? ''}
                                    onChange={(e) => setUserId(e.target.value === '' ? null : parseInt(e.target.value))}
                                />
                            </Form.Group>
                            <Form.Group className="mb-3">
                                <Form.Label>Vehicle ID</Form.Label>
                                <Form.Control
                                    type="number"
                                    placeholder="Enter vehicle ID"
                                    value={vehicleId ?? ''}
                                    onChange={(e) => setVehicleId(e.target.value === '' ? null : parseInt(e.target.value))}
                                />
                            </Form.Group>
                        </Form>
                    </Modal.Body>
                    <Modal.Footer>
                        <Button variant="info" onClick={() => {
                            setUserId(null);
                            setVehicleId(null);
                        }}>
                            Clear
                        </Button>
                        <Button variant="outline-warning" onClick={() => setShowFilter(false)}>
                            Apply
                        </Button>
                    </Modal.Footer>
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
