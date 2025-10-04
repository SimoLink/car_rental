import React, { useState, useEffect } from 'react';
import {Button, ListGroup, Row, Col, Modal, Form} from 'react-bootstrap';
import {useNavigate, useParams} from 'react-router-dom';
import '../style/list.css';
import { MaintenanceRecord } from '../utils/interfaces';
import Pagination from "../components/Pagination.tsx";
import API from "../service/API.ts";
import Select from "react-select";


const MaintenanceList: React.FC = () => {
    const {vehicleId} = useParams();
    const [maintenances, setMaintenances] = useState<MaintenanceRecord[]>([]);
    const navigate = useNavigate();
    const [show, setShow] = useState(false);
    const [to,setTo] = useState<string>('');
    const [from,setFrom] = useState<string>('');
    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(10);
    const [loading, setLoading] = useState(true);
    const [filter, setFilter] = useState({
        from: '',
        to: '',
    });
    const [showSort, setShowSort] = useState(false);

    const [sortByOption, setSortByOption] = useState<{value: string, label: string} | null>(null);
    const [sortDirectionOption, setSortDirectionOption] = useState<{value: string, label: string} | null>(null);

    const [sort, setSort] = useState({
        sortBy: '',
        sortDirection: '',
    });

    useEffect(() => {
        setLoading(true)
        const loadData = async() => {
            setTotalPages(2)
            try {
                const data: MaintenanceRecord[] | undefined = await API.getAllMaintenance(
                    vehicleId as unknown as number,
                    from,
                    to,
                    currentPage-1,
                    10,
                    sort.sortBy,
                    sort.sortDirection
                );
                if (data) {
                    setMaintenances(data);
                    setLoading(false);
                }
            } catch (error) {
                console.error("Error loading data:", error);
            }
        }
        void loadData()
    }, [filter, currentPage, sort, vehicleId, from, to]);

    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };

    const handleClose = () => setShow(false);

    const applyFilters = () => {
        setFilter({ from, to });
        setShow(false);
    };

    const clearFilter = () => {
        setFrom('');
        setTo('');
        setShow(false);
        setFilter({ from: '', to: '' })
    }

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

    return (
        <div>
            <div className="d-flex justify-content-between align-items-center">
                <h1>Maintenance</h1>
                <Button className='add-button' onClick={() => navigate('new')}>
                    Add Maintenance
                </Button>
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
                {/* ... il resto del JSX rimane invariato ... */}
                <ListGroup className='document-list-item'>
                    <ListGroup.Item className='document-list-item-header'>
                        <Row>
                            <Col md={2}>Maintenance ID</Col>
                            <Col md={3}>Service date</Col>
                            <Col md={2}>Next service date</Col>
                        </Row>
                    </ListGroup.Item>
                    {maintenances.length>0 && maintenances.map((man) => (
                        <ListGroup.Item
                            key={man.maintenanceId}
                            onClick={() => navigate(`${man.maintenanceId}`)}
                        >
                            <Row className="align-items-center">
                                <Col md={2} >{man.maintenanceId}</Col>
                                <Col md={3} >{man.serviceDate}</Col>
                                <Col md={2}>{man.endServiceDate}</Col>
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
            {/* ... Modal per i filtri rimane invariato ... */}
            <Modal show={show} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title>Filters</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group
                            className="mb-3"
                        >
                            <Form.Label>From</Form.Label>
                            <Form.Control type="date" value={from} onChange={(event) => setFrom(event.target.value)}/>
                        </Form.Group>
                        <Form.Group
                            className="mb-3"
                        >
                            <Form.Label>To</Form.Label>
                            <Form.Control type="date" value={to} onChange={(event) => setTo(event.target.value)}/>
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
        </div>
    );
};

export default MaintenanceList;