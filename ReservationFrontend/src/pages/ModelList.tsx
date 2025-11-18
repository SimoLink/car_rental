import React, { useState, useEffect } from 'react';
import {Button, Row, Col, Modal, Form, Table} from 'react-bootstrap';
import { PiTrash } from 'react-icons/pi';
import { useNavigate } from 'react-router-dom';
import '../style/list.css';
import Pagination from "../components/Pagination.tsx";
import API from "../service/API.ts";
import {toast} from "react-toastify";
import { engineTypeOptions, transmissionTypeOptions } from '../utils/interfaces.ts';
import Select from "react-select";
import {CarModel} from "../utils/interfaces.ts";
import {useUser} from "./UserContext.tsx";

const ModelList: React.FC = () => {
    const [carModels, setCarModels] = useState<CarModel[]>([]);
    const navigate = useNavigate();
    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [loading, setLoading] = useState(true);
    const [show, setShow] = useState(false);
    const [brand, setBrand] = useState('');
    const [model, setModel] = useState('');
    const [segment, setSegment] = useState<string>('');
    const [engineType, setEngineType] = useState<{value:string,label:string}>({value:'',label:''});
    const [transmissionType, setTransmissionType] = useState<{value:string,label:string}>({value:'',label:''});
    const [minCostPerDay, setMinCostPerDay] = useState<number | null>(null);
    const [maxCostPerDay, setMaxCostPerDay] = useState<number | null>(null);
    const [keySort, setKeySort] = useState({value: 'id', label: 'id'});
    const [sortOrder, setSortOrder] = useState({value: 'asc', label: 'Ascending'});
    const [showSort, setShowSort] = useState(false);
    const [sort, setSort] = useState<string>('');
    const [filter,setFilter] = useState<{brand: string,model:string,segment:string,engineType: string,transmissionType:string,minCostPerDay: number | null,maxCostPerDay: number | null}>
    ({brand: '',model:'',segment:'',engineType: '',transmissionType:'',minCostPerDay: null,maxCostPerDay: null});
    const { dbUser, isLoading } = useUser();
    const PAGE_SIZE = 10;

    const userRole = dbUser?.role;
    const canEdit = userRole === "FLEET_MANAGER";
    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };
    const clearFilter = () => {
        setShow(false);
        setBrand('');
        setModel('');
        setSegment('');
        setEngineType({ value: '', label: '' });
        setTransmissionType({ value: '', label: '' });
        setMinCostPerDay(null);
        setMaxCostPerDay(null);
        setFilter({
            brand: '',
            model: '',
            segment: '',
            engineType: '',
            transmissionType: '',
            minCostPerDay: null,
            maxCostPerDay: null,
        });
    }

    const handleClose = () => setShow(false);


    useEffect(() => {
        const loadData = async () => {
            setLoading(true);
            try {
                const data : CarModel[] | undefined = await API.getAllCarModels(currentPage-1,10,filter.model,filter.brand,filter.segment,filter.engineType,filter.transmissionType,filter.minCostPerDay,filter.maxCostPerDay,sort);
                if(!data)
                    return;
                setCarModels(data);
                if (data.length < PAGE_SIZE) {
                    setTotalPages(currentPage);
                } else {
                    setTotalPages(currentPage + 1);
                }
                setLoading(false)
            }
            catch (error: unknown) {
                if (error instanceof Error) {
                    console.error(error);
                    toast.error(`Error: ${error.message}`);
                } else {
                    console.error('Unknown error', error);
                    toast.error('An unknown error occurred.');
                }
            }

        }
        void loadData();
    }, [currentPage,filter,sort]);

    const deleteCarModel = async (id: number) => {
        try{
            await API.deleteCarModel(id);
            setCarModels(carModels.filter(car => car.carModelId !== id));
            toast.success(`Model #${id} deleted.`);
        }
        catch (error: unknown) {
            if (error instanceof Error) {
                console.error(error);
                toast.error(`Error: ${error.message}`);
            } else {
                console.error('Unknown error', error);
                toast.error('An unknown error occurred.');
            }
        }

    }

    const handleTransmissionTypeChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setTransmissionType(selectedOption);
        } else {
            setTransmissionType({value:'',label:''});
        }
    };

    const handleEngineTypeChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setEngineType(selectedOption);
        } else {
            setEngineType({value:'',label:''});
        }
    };

    const applyFilters = () => {
        setFilter({
            brand: brand,
            model: model,
            segment: segment,
            engineType: engineType.value,
            transmissionType: transmissionType.value,
            minCostPerDay: minCostPerDay,
            maxCostPerDay: maxCostPerDay
        });
        setShow(false);
    }

    const handleSortOrderChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setSortOrder(selectedOption);
        } else {
            setSortOrder({value: 'asc', label: 'Ascending'});
        }
    };

    const handleKeySortChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setKeySort(selectedOption);
        } else {
            setKeySort({value: 'id', label: 'id'});
        }
    };

    const applySort = () => {
        setSort(`${keySort.value},${sortOrder.value}`);
        setShowSort(false);
    }

    const clearSort = () => {
        setShowSort(false);
        setKeySort({value: 'id', label: 'id'});
        setSortOrder({value: 'asc', label: 'Ascending'});
        setSort('');
    }

    if (isLoading) {
        return (
            <div className="layout-container">
                <h1>Car Models</h1>
                <p>Loading user permissions...</p>
            </div>
        );
    }

    return (
        <div className="layout-container">

            <div className="layout-container-title">
                <h1>Car Models</h1>
                {canEdit && (
                    <Button className='add-button' onClick={() => navigate('new')}>
                        Add Car Model
                    </Button>
                )}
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
                        <th>Model</th>
                        <th>Brand</th>
                        <th>Segment</th>
                        <th>Cost/Day</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    {loading && (
                        <tr>
                            <td colSpan={6} className="text-center">
                                Loading models list...
                            </td>
                        </tr>
                    )}
                    {!loading && carModels.length === 0 && (
                        <tr>
                            <td colSpan={6} className="text-center document-list-empty">
                                No models available.
                            </td>
                        </tr>
                    )}
                    {!loading && carModels.map((car) => (
                        <tr key={car.carModelId} onClick={() => navigate(`${car.carModelId}`)}>
                            <td>{car.carModelId}</td>
                            <td>{car.model}</td>
                            <td>{car.brand}</td>
                            <td>{car.segment}</td>
                            <td>€{car.costPerDay.toFixed(2)}</td>
                            <td className="action-cell">
                                {canEdit && (
                                    <Button
                                        variant="outline-danger"
                                        size="sm"
                                        className="delete-button"
                                        title={`Delete model #${car.carModelId}`}
                                        onClick={async (e) => {
                                            e.stopPropagation();
                                            await deleteCarModel(car.carModelId);
                                        }}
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

            <Pagination currentPage={currentPage} handlePageChange={handlePageChange} totalPages={totalPages}/>

            <Modal show={show} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title>Filters</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Row>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Label>Brand</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={brand}
                                        onChange={(e) => setBrand(e.target.value)}
                                        placeholder="Enter brand"
                                    />
                                </Form.Group>
                                <Form.Group className="mb-3">
                                    <Form.Label>Model</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={model}
                                        onChange={(e) => setModel(e.target.value)}
                                        placeholder="Enter model"
                                    />
                                </Form.Group>
                                <Form.Group className="mb-3">
                                    <Form.Label>Segment</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={segment}
                                        onChange={(e) => setSegment(e.target.value)}
                                        placeholder="Enter segment"
                                    />
                                </Form.Group>
                            </Col>

                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Label>Engine Type</Form.Label>
                                    <Select
                                        classNamePrefix="custom-select"
                                        options={engineTypeOptions}
                                        value={engineType.value ? engineType : null}
                                        onChange={handleEngineTypeChange}
                                        placeholder="Select engine type"
                                        isClearable
                                    />
                                </Form.Group>
                                <Form.Group className="mb-3">
                                    <Form.Label>Transmission Type</Form.Label>
                                    <Select
                                        classNamePrefix="custom-select"
                                        options={transmissionTypeOptions}
                                        value={transmissionType.value ? transmissionType : null}
                                        onChange={handleTransmissionTypeChange}
                                        placeholder="Select transmission"
                                        isClearable
                                    />
                                </Form.Group>
                            </Col>
                        </Row>
                        <Row>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Label>Min Cost per Day</Form.Label>
                                    <Form.Control
                                        type="number"
                                        value={minCostPerDay || ''}
                                        onChange={(e) => setMinCostPerDay(e.target.value ? Number(e.target.value) : null)}
                                        placeholder="Min €"
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Label>Max Cost per Day</Form.Label>
                                    <Form.Control
                                        type="number"
                                        value={maxCostPerDay || ''}
                                        onChange={(e) => setMaxCostPerDay(e.target.value ? Number(e.target.value) : null)}
                                        placeholder="Max €"
                                    />
                                </Form.Group>
                            </Col>
                        </Row>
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
                                    { value: 'brand', label: 'Brand' },
                                    { value: 'model', label: 'Model' },
                                    { value: 'segment', label: 'Segment' },
                                    { value: 'engineType', label: 'Engine Type' },
                                    { value: 'transmissionType', label: 'Transmission Type' },
                                    { value: 'costPerDay', label: 'Cost Per Day'}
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
                                    { value: 'asc', label: 'Ascending' },
                                    { value: 'desc', label: 'Descending' },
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
        </div>
    );
};

export default ModelList;