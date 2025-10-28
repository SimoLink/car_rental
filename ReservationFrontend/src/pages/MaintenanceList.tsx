import React, { useState, useEffect } from 'react';
import {Button, Modal, Form, Table} from 'react-bootstrap';
import {useLocation, useNavigate} from 'react-router-dom';
import '../style/list.css';
import '../style/form.css';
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

    const [filter, setFilter] = useState({
        from: '',
        to: '',
        vehicleId: '',
    });

    const [showVehicleModal, setShowVehicleModal] = useState(false);
    const [allVehicles, setAllVehicles] = useState<VehicleInt[]>([]);
    const [vehicleSearch, setVehicleSearch] = useState('');

    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [loading, setLoading] = useState(true);
    const [showSort, setShowSort] = useState(false);
    const PAGE_SIZE = 10;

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
            setVehicleIdInput(preselectedVehicleId);
            setSelectedVehicleIdentifier(preselectedVehicleIdentifier || `ID: ${preselectedVehicleId}`);
            navigate(location.pathname, { replace: true, state: {} });
        }
    }, [location.state, location.pathname, navigate]);

    useEffect(() => {
        setLoading(true);
        const loadData = async () => {
            try {
                const vehicleIdNum = filter.vehicleId ? parseInt(filter.vehicleId, 10) : null;
                const fromDateTime = filter.from ? `${filter.from}T00:00:00` : '';
                const toDateTime = filter.to ? `${filter.to}T23:59:59` : '';

                const data: MaintenanceRecord[] | undefined = await API.getAllMaintenance(
                    vehicleIdNum,
                    fromDateTime,
                    toDateTime,
                    currentPage - 1,
                    PAGE_SIZE,
                    sort.sortBy,
                    sort.sortDirection
                );

                if (data && data.length > 0) {
                    setMaintenances(data);

                    if (data.length < PAGE_SIZE) {
                        setTotalPages(currentPage);
                    } else {
                        setTotalPages(currentPage + 1);
                    }
                } else {
                    setMaintenances([]);
                    setTotalPages(currentPage);
                }
            } catch (error) {
                console.error("Errore durante il caricamento dei dati:", error);
                toast.error("Impossibile caricare la lista delle manutenzioni.");
                setMaintenances([]);
                setTotalPages(currentPage);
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
        setCurrentPage(1);
        setFilter({ from: fromInput, to: toInput, vehicleId: vehicleIdInput });
        setShow(false);
    };

    const clearFilter = () => {
        setCurrentPage(1);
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
        setCurrentPage(1);
        setSort({
            sortBy: sortByOption?.value || '',
            sortDirection: sortDirectionOption?.value.toUpperCase() || '',
        });
        setShowSort(false);
    }

    const clearSort = () => {
        setCurrentPage(1);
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
            <div className="layout-container text-center">
                <h1>Maintenances</h1>
                <p>Loading user permissions...</p>
            </div>
        );
    }

    return (
        <div className="layout-container">
            <div className="layout-container-title">
                <h1>All Maintenances</h1>
                {canEdit && <Button className='add-button' onClick={handleAddMaintenance}>
                    Add Maintenance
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
                        <th>Maintenance ID</th>
                        <th>Vehicle ID</th>
                        <th>Service Date</th>
                        <th>End Service Date</th>
                    </tr>
                    </thead>
                    <tbody>
                    {loading && (
                        <tr>
                            <td colSpan={4} className="text-center">
                                Loading maintenances list...
                            </td>
                        </tr>
                    )}
                    {!loading && maintenances.length === 0 && (
                        <tr>
                            <td colSpan={4} className="text-center document-list-empty">
                                No maintenances available.
                            </td>
                        </tr>
                    )}
                    {!loading && maintenances.map((man) => (
                        <tr key={man.maintenanceId} onClick={() => navigate(`/ui/maintenance/${man.maintenanceId}`)}>
                            <td>{man.maintenanceId}</td>
                            <td>{man.vehicleId}</td>
                            <td>{new Date(man.serviceDate).toLocaleDateString()}</td>
                            <td>{man.endServiceDate ? new Date(man.endServiceDate).toLocaleDateString() : 'N/A'}</td>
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
                            <Form.Label>From Date</Form.Label>
                            <Form.Control type="date" value={fromInput} onChange={(event) => setFromInput(event.target.value)}/>
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>To Date</Form.Label>
                            <Form.Control type="date" value={toInput} onChange={(event) => setToInput(event.target.value)}/>
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={clearFilter}>Clear</Button>
                    <Button variant="primary" onClick={applyFilters}>Apply</Button>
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
                                classNamePrefix="custom-select"
                                options={[
                                    { value: 'serviceDate', label: 'Service Date' },
                                    { value: 'endServiceDate', label: 'End Service Date' },
                                ]}
                                value={sortByOption}
                                onChange={handleSortByChange}
                                placeholder="Select field..."
                                isClearable
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Order</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                options={[
                                    { value: 'asc', label: 'Ascending' },
                                    { value: 'desc', label: 'Descending' },
                                ]}
                                value={sortDirectionOption}
                                onChange={handleSortDirectionChange}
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
