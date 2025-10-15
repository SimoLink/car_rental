import React, { useState, useEffect } from 'react';
import {Button, ListGroup, Row, Col, Modal, Form} from 'react-bootstrap';
import { PiTrash } from 'react-icons/pi';
import { useNavigate } from 'react-router-dom';
import '../style/list.css';
import '../style/form.css'
import Pagination from "../components/Pagination.tsx";
import API from "../service/API.ts";
import {CarModel, VehicleInt, vehicleStatusOptions} from "../utils/interfaces.ts";
import Select from "react-select";
import {toast} from "react-toastify";
import {useUser} from "./UserContext.tsx";

const ModelList: React.FC = () => {
    const [vehicles, setVehicles] = useState<VehicleInt[]>([]);
    const navigate = useNavigate();
    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [loading, setLoading] = useState(true);
    const [show, setShow] = useState(false);
    const [status, setStatus] = useState({value: '', label: ''});
    const [carModels, setCarModels] = useState<CarModel[]>([]);
    const [pendingCleaningOrRepairs, setPendingCleaningOrRepairs] = useState({value: false, label: ''});
    const [model, setModel] = useState<{value:null | number, label: string}>({value:null, label:''});
    const [filter, setFilter] = useState<{status: string ,carModelId: number | null, pendingCleaningOrRepairs: string}>({
        status: '',
        carModelId: null,
        pendingCleaningOrRepairs: ''
    });
    const [showSort, setShowSort] = useState(false);
    const [keySort, setKeySort] = useState({value: '', label: ''});
    const [sortOrder, setSortOrder] = useState({value: '', label: ''});
    const [sort, setSort] = useState({
        key: '',
        order: '',
    });

    const { dbUser, isLoading } = useUser();

    const userRole = dbUser?.role;
    const canEdit = userRole === "FLEET_MANAGER";

    useEffect(() => {
        setLoading(true)
        const loadData = async() => {
            setTotalPages(1)
            try{
                const data : VehicleInt[] | undefined = await API.getAllVehicles(currentPage-1,10,filter.carModelId,filter.status,filter.pendingCleaningOrRepairs,sort.key,sort.order);
                const cars = await API.getAllCarModels(0,100,'','','','','',null,null,'');
                if(!cars)
                    return
                setCarModels(cars)
                if(!data)
                    return
                setVehicles(data);
                setLoading(false)
            }
            catch (error: unknown) {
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

        }

        void loadData();
    }, [currentPage,filter,sort]);


    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };

    const handleStatusChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setStatus(selectedOption);
        }
    };

    const handleModelChange = (selectedOption: { value: number | null; label: string } | null) => {
        if (selectedOption) {
            setModel(selectedOption);
        }
    };

    const handlePendingCleaningOrRepairs = (selectedOption: { value: boolean; label: string } | null) => {
        if (selectedOption) {
            setPendingCleaningOrRepairs(selectedOption);
        }
    };

    const clearFilter = () => {
        setStatus({value: '', label: ''});
        setModel({value: null, label: ''});
        setShow(false);
        setFilter({
            status: '',
            carModelId: null,
            pendingCleaningOrRepairs: ''
        })
    }

    const deleteVehicle = async (id: number) => {
        await API.deleteVehicle(id);
        setVehicles((prevVehicles) => prevVehicles.filter((vehicle) => vehicle.vehicleId !== id));
    }

    const handleClose = () => setShow(false);

    const applyFilters = async () => {
        setShow(false);
        setFilter({
            status: status.value,
            carModelId: model.value,
            pendingCleaningOrRepairs: pendingCleaningOrRepairs.value.toString()
        })
    }

    const handleSortOrderChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setSortOrder(selectedOption);
        }
    };

    const handleKeySortChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setKeySort(selectedOption);
        }
    };
    const applySort = () => {
        setSort({
            key: keySort.value,
            order: sortOrder.value.toUpperCase(),
        });
        setShowSort(false);
    }

    const clearSort = () => {
        setShowSort(false);
        setKeySort({value: '', label: ''});
        setSortOrder({value: '', label: ''});
        setSort({
            key: '',
            order: '',
        });
    }

    if (isLoading) {
        return (
            <div>
                <h1>Vehicles List</h1>
                <div className="document-list">
                    <p>Loading user permissions...</p>
                </div>
            </div>
        );
    }

    return (
        <div>
            <div className="d-flex justify-content-between align-items-center">
                <h1>Vehicles</h1>
                { canEdit && <Button className='add-button' onClick={() => navigate('new')}>
                    Add Vehicle
                </Button> }
            </div>
            <div className="filter-container">
            <Button onClick={()=>setShow(true)} className='filter-button'>
                Filters
            </Button>
                <Button className='filter-button' onClick={()=>setShowSort(true)}>
                    Sort
                </Button>
            </div>
            <div className="document-list">
                <ListGroup className='document-list-item'>
                    <ListGroup.Item className='document-list-item-header'>
                        <Row>
                            <Col md={2}>License Plate</Col>
                            <Col md={3}>Model</Col>
                            <Col md={2}>Availability</Col>
                            <Col md={2}></Col>
                        </Row>
                    </ListGroup.Item>
                    {vehicles.length > 0 && vehicles.map((car) => (
                        <ListGroup.Item
                            key={car.vehicleId}
                            onClick={() => navigate(`${car.vehicleId}`)}
                        >
                            <Row className="align-items-center">
                                <Col md={2} >{car.licensePlate}</Col>
                                <Col md={3} >{car.carModel}</Col>
                                <Col md={2}>{car.status}</Col>
                                <Col md={2} className='fileicon' role="button">
                  <span className='filesymbol' role="button" onClick={async (e) => {
                      e.stopPropagation();
                      await deleteVehicle(car.vehicleId);
                  }}>
                      { canEdit &&  <PiTrash size={22}></PiTrash> }
                  </span>
                                </Col>
                            </Row>
                        </ListGroup.Item>
                    ))}
                    <ListGroup.Item className="document-list-empty" hidden={!loading && vehicles.length > 0}>
                        <Row>
                            <Col className="text-center" md={12}>
                                {loading ? "Loading vehicles list..." : "No vehicle available."}
                            </Col>
                        </Row>
                    </ListGroup.Item>
                </ListGroup>
                <Pagination currentPage={currentPage} handlePageChange={handlePageChange} totalPages={totalPages}/>
            </div>
            <Modal show={show} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title>Filters</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group
                            className="mb-3"
                        >
                            <Form.Label>Status</Form.Label>
                            <Select<{ value: string; label: string }>
                                classNamePrefix="custom-select"
                                value={status}
                                options={vehicleStatusOptions}
                                placeholder="Select Status"
                                onChange={handleStatusChange}
                            >
                            </Select>
                        </Form.Group>
                        <Form.Group
                            className="mb-3"
                        >
                            <Form.Label>Model</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                value={model}
                                options={carModels.length > 0 ? carModels.map((car) => ({ value: car.carModelId, label: car.model })) : []}
                                placeholder="Model"
                                onChange={handleModelChange}
                            >
                            </Select>
                        </Form.Group>
                        <Form.Group
                            className="mb-3"
                        >
                            <Form.Label>Pending Cleaning or Repairs</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                value={pendingCleaningOrRepairs}
                                options={[
                                    { value: true, label: 'Yes' },
                                    { value: false, label: 'No' }
                                ]}
                                placeholder="Pending Cleaning or Repairs"
                                onChange={handlePendingCleaningOrRepairs}
                            />
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="info" onClick={clearFilter}>
                        Clear
                    </Button>
                    <Button onClick={applyFilters} variant="outline-warning">
                        Apply
                    </Button>
                </Modal.Footer>
            </Modal>
            <Modal show={showSort} onHide={()=>setShowSort(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Sort</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Label>Sort By</Form.Label>
                            <Select
                                options={[
                                    { value: 'licensePlate', label: 'License Plate' },
                                    { value: 'kilometresTravelled', label: 'Kilometres Travelled' },
                                    { value: 'status', label: 'Status' },
                                    { value: 'pendingCleaningOrRepairs', label: 'Pending Cleaning Or Repairs' },
                                ]}
                                value={keySort}
                                onChange={handleKeySortChange}
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Order</Form.Label>
                            <Select
                                options={[
                                    { value: 'asc', label: 'Ascending' },
                                    { value: 'desc', label: 'Descending' },
                                ]}
                                value={sortOrder}
                                onChange={handleSortOrderChange}
                            />
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="info" onClick={clearSort}>
                        Clear
                    </Button>
                    <Button variant="outline-warning" onClick={applySort}>
                        Apply
                    </Button>
                </Modal.Footer>
            </Modal>
        </div>
    );
};

export default ModelList;