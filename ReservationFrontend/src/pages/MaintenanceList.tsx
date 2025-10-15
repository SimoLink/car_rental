import React, { useState, useEffect } from 'react';
import {Button, ListGroup, Row, Col, Modal, Form, Table} from 'react-bootstrap';
import {useLocation, useNavigate} from 'react-router-dom';
import '../style/list.css';
import {MaintenanceRecord, VehicleInt} from '../utils/interfaces';
import Pagination from "../components/Pagination.tsx";
import API from "../service/API.ts";
import Select from "react-select";
import {toast} from "react-toastify";
import {useUser} from "./UserContext.tsx";

const MaintenanceList: React.FC = () => {
    const [maintenances, setMaintenances] = useState<MaintenanceRecord[]>([]);
    const navigate = useNavigate();
    const [show, setShow] = useState(false);
    const location = useLocation();

    const [fromInput, setFromInput] = useState<string>('');
    const [toInput, setToInput] = useState<string>('');
    const [vehicleIdInput, setVehicleIdInput] = useState<string>('');
    const [selectedVehicleIdentifier, setSelectedVehicleIdentifier] = useState('');
    const [, setVehicleIdFilter] = useState<string>('');

    const [filter, setFilter] = useState({
        from: '',
        to: '',
        vehicleId: '',
    });

    const [showVehicleModal, setShowVehicleModal] = useState(false);
    const [allVehicles, setAllVehicles] = useState<VehicleInt[]>([]);
    const [vehicleSearch, setVehicleSearch] = useState('');

    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(10);
    const [loading, setLoading] = useState(true);
    const [showSort, setShowSort] = useState(false);

    const [sortByOption, setSortByOption] = useState<{value: string, label: string} | null>(null);
    const [sortDirectionOption, setSortDirectionOption] = useState<{value: string, label: string} | null>(null);

    const [sort, setSort] = useState({
        sortBy: '',
        sortDirection: '',
    });

    const { dbUser, isLoading } = useUser();

    const userRole = dbUser?.role;
    const canEdit = userRole === "MANAGER" || userRole === "FLEET_MANAGER";

    useEffect(() => {
        const preselectedVehicleId = location.state?.preselectedVehicleId;
        const preselectedVehicleIdentifier = location.state?.preselectedVehicleIdentifier;

        if (preselectedVehicleId) {
            setFilter(prevFilter => ({ ...prevFilter, vehicleId: preselectedVehicleId }));

            setVehicleIdFilter(preselectedVehicleId);
            setSelectedVehicleIdentifier(preselectedVehicleIdentifier || `ID: ${preselectedVehicleId}`);


            navigate(location.pathname, { replace: true });
        }
    }, []);

    useEffect(() => {
        setLoading(true);
        const loadData = async () => {
            setTotalPages(2);
            try {
                const vehicleIdNum = filter.vehicleId ? parseInt(filter.vehicleId, 10) : null;


                const fromDateTime = filter.from ? `${filter.from}T00:00:00` : '';

                const toDateTime = filter.to ? `${filter.to}T23:59:59` : '';

                const data: MaintenanceRecord[] | undefined = await API.getAllMaintenance(
                    vehicleIdNum,
                    fromDateTime,
                    toDateTime,
                    currentPage - 1,
                    10,
                    sort.sortBy,
                    sort.sortDirection
                );

                if (data) {
                    setMaintenances(data);
                } else {
                    setMaintenances([]);
                }
            } catch (error) {
                console.error("Errore durante il caricamento dei dati:", error);
                toast.error("Impossibile caricare la lista delle manutenzioni.");
                setMaintenances([]);
            } finally {
                setLoading(false);
            }
        };
        void loadData();
    }, [filter, currentPage, sort]);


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

    const handlePageChange = (page: number) => setCurrentPage(page);
    const handleClose = () => setShow(false);

    const applyFilters = () => {
        setFilter({ from: fromInput, to: toInput, vehicleId: vehicleIdInput });
        setShow(false);
    };

    const clearFilter = () => {
        setFromInput('');
        setToInput('');
        setVehicleIdInput('');
        setSelectedVehicleIdentifier('');
        setFilter({ from: '', to: '', vehicleId: '' });
        setShow(false);
    };

    const handleSortDirectionChange = (selectedOption: { value: string; label: string } | null) => {
        setSortDirectionOption(selectedOption);
    };

    const handleSortByChange = (selectedOption: { value: string; label: string } | null) => {
        setSortByOption(selectedOption);
    };

    const applySort = () => {
        setSort({
            sortBy: sortByOption?.value || '',
            sortDirection: sortDirectionOption?.value.toUpperCase() || '',
        });
        setShowSort(false);
    }

    const clearSort = () => {
        setShowSort(false);
        setSortByOption(null);
        setSortDirectionOption(null);
        setSort({
            sortBy: '',
            sortDirection: '',
        });
    }

    const handleAddMaintenance = () => {
        if (filter.vehicleId) {
            navigate('/ui/maintenance/new', {
                state: {
                    vehicleId: filter.vehicleId,
                    vehicleIdentifier: selectedVehicleIdentifier
                }
            });
        } else {
            navigate('/ui/maintenance/new');
        }
    };

    if (isLoading) {
        return (
            <div>
                <h1>Maintenances</h1>
                <div className="document-list">
                    <p>Loading user permissions...</p>
                </div>
            </div>
        );
    }

    return (
        <div>
            <div className="d-flex justify-content-between align-items-center">
                <h1>All Maintenances</h1>
                {canEdit && <Button className='add-button' onClick={handleAddMaintenance}>
                    Add Maintenance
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
                            <Col md={2}>Maintenance ID</Col>
                            <Col md={2}>Vehicle ID</Col>
                            <Col md={3}>Service date</Col>
                            <Col md={3}>Next service date</Col>
                        </Row>
                    </ListGroup.Item>
                    {maintenances.length > 0 && maintenances.map((man) => (
                        <ListGroup.Item
                            key={man.maintenanceId}
                            onClick={() => navigate(`/ui/maintenance/${man.maintenanceId}`)}
                        >
                            <Row className="align-items-center">
                                <Col md={2}>{man.maintenanceId}</Col>
                                <Col md={2}>{man.vehicleId}</Col>
                                <Col md={3}>{man.serviceDate.substring(0, 10)}</Col>
                                <Col md={3}>{man.endServiceDate ? man.endServiceDate.substring(0, 10) : 'N/A'}</Col>
                            </Row>
                        </ListGroup.Item>
                    ))}
                    <ListGroup.Item className="document-list-empty" hidden={!loading && maintenances.length > 0}>
                        <Row>
                            <Col className="text-center" md={12}>
                                {loading ? "Loading maintenances list..." : "No maintenances available."}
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
                        <Form.Group className="mb-3">
                            <Form.Label>From</Form.Label>
                            <Form.Control type="date" value={fromInput} onChange={(event) => setFromInput(event.target.value)}/>
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>To</Form.Label>
                            <Form.Control type="date" value={toInput} onChange={(event) => setToInput(event.target.value)}/>
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="info" onClick={clearFilter}>Clear</Button>
                    <Button onClick={applyFilters} variant="outline-warning">Apply</Button>
                </Modal.Footer>
            </Modal>
            <Modal show={showSort} onHide={() => setShowSort(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Sort</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Label>Sort By</Form.Label>
                            <Select
                                options={[
                                    { value: 'serviceDate', label: 'Service Date' },
                                    { value: 'nextServiceDate', label: 'Next Service Date' },
                                    { value: 'defectDescription', label: 'Defect Description' },
                                    { value: 'maintenanceDescription', label: 'Maintenance Description' },
                                ]}
                                value={sortByOption}
                                onChange={handleSortByChange}
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Order</Form.Label>
                            <Select
                                options={[
                                    { value: 'asc', label: 'Ascending' },
                                    { value: 'desc', label: 'Descending' },
                                ]}
                                value={sortDirectionOption}
                                onChange={handleSortDirectionChange}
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
                                                setVehicleIdInput(vehicle.vehicleId.toString());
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
        </div>
    );
};

export default MaintenanceList;