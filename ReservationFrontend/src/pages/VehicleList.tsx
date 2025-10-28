import React, { useState, useEffect } from 'react';
import {Button, Modal, Form, Table} from 'react-bootstrap';
import { PiTrash } from 'react-icons/pi';
import { useNavigate } from 'react-router-dom';
import '../style/list.css';
import '../style/form.css';
import Pagination from "../components/Pagination.tsx";
import API from "../service/API.ts";
import {CarModel, VehicleInt, vehicleStatusOptions} from "../utils/interfaces.ts";
import Select from "react-select";
import {toast} from "react-toastify";
import {useUser} from "./UserContext.tsx";

const VehicleList: React.FC = () => {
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
    const PAGE_SIZE = 10;
    const userRole = dbUser?.role;
    const canEdit = userRole === "FLEET_MANAGER";

    useEffect(() => {
        setLoading(true)
        const loadData = async() => {
            setTotalPages(1)
            try{
                const data : VehicleInt[] | undefined = await API.getAllVehicles(currentPage-1,PAGE_SIZE,filter.carModelId,filter.status,filter.pendingCleaningOrRepairs,sort.key,sort.order);
                const cars = await API.getAllCarModels(0,100,'','','','','',null,null,'');
                if(cars) {
                    setCarModels(cars)
                }

                if(data && data.length > 0) {
                    setVehicles(data);

                    if (data.length < PAGE_SIZE) {
                        setTotalPages(currentPage);
                    } else {
                        setTotalPages(currentPage + 1);
                    }

                } else {
                    setVehicles([]);
                    setTotalPages(currentPage);
                }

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
                setTotalPages(currentPage);
            } finally {
                setLoading(false);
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
        toast.success(`Vehicle #${id} deleted.`);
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
            <div className="layout-container">
                <h1>Vehicles List</h1>
                <p>Loading user permissions...</p>
            </div>
        );
    }

    return (
        <div className="layout-container">
            <div className="layout-container-title">
                <h1>Vehicles</h1>
                { canEdit && <Button className='add-button' onClick={() => navigate('new')}>
                    Add Vehicle
                </Button> }
            </div>

            <div className="controls-container">
                <div style={{ flexGrow: 1 }}></div>
                <div className="filter-buttons">
                    <Button onClick={()=>setShow(true)} className='filter-button'>
                        Filters
                    </Button>
                    <Button className='filter-button' onClick={()=>setShowSort(true)}>
                        Sort
                    </Button>
                </div>
            </div>

            <div className="table-wrapper">
                <Table hover className="reservation-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>License Plate</th>
                        <th>Model</th>
                        <th>Status</th>
                        <th>Kilometres</th>
                        <th>Needs Service</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    {loading && (
                        <tr>
                            <td colSpan={7} className="text-center">
                                Loading vehicles list...
                            </td>
                        </tr>
                    )}
                    {!loading && vehicles.length === 0 && (
                        <tr>
                            <td colSpan={7} className="text-center document-list-empty">
                                No vehicle available.
                            </td>
                        </tr>
                    )}
                    {!loading && vehicles.map((car) => (
                        <tr key={car.vehicleId} onClick={() => navigate(`${car.vehicleId}`)}>
                            <td>{car.vehicleId}</td>
                            <td>{car.licensePlate}</td>
                            <td>{car.carModel}</td>
                            <td>
                                <span className={`status-badge status-${car.status?.toLowerCase()}`}>
                                        {car.status}
                                    </span>
                            </td>
                            <td>{car.kilometresTravelled} km</td>
                            <td>
                                    <span style={{ color: car.pendingCleaningOrRepairs ? '#dc3545' : '#198754' }}>
                                        {car.pendingCleaningOrRepairs ? 'Yes' : 'No'}
                                    </span>
                            </td>
                            <td className="action-cell">
                                { canEdit &&
                                    <Button
                                        variant="outline-danger"
                                        size="sm"
                                        className="delete-button"
                                        title={`Delete vehicle #${car.vehicleId}`}
                                        onClick={async (e) => {
                                            e.stopPropagation();
                                            await deleteVehicle(car.vehicleId);
                                        }}
                                    >
                                        <PiTrash size={18} />
                                    </Button>
                                }
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </Table>
            </div>

            <Pagination currentPage={currentPage} handlePageChange={handlePageChange} totalPages={totalPages}/>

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
                    <Button variant="secondary" onClick={clearFilter}>
                        Clear
                    </Button>
                    <Button onClick={applyFilters} variant="primary">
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
                    <Button variant="secondary" onClick={clearSort}>
                        Clear
                    </Button>
                    <Button variant="primary" onClick={applySort}>
                        Apply
                    </Button>
                </Modal.Footer>
            </Modal>
        </div>
    );
};

export default VehicleList;
