import React, { useState, useEffect } from 'react';
import {Button, ListGroup, Row, Col, Modal, Form} from 'react-bootstrap';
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
    const [totalPages, setTotalPages] = useState(10);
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

    const userRole = dbUser?.role;
    const canEdit = userRole === "MANAGER" || userRole === "FLEET_MANAGER";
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
                setTotalPages(2);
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
        }
    };

    const handleEngineTypeChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setEngineType(selectedOption);
        }
    };

    const applyFilters = () => {
        setFilter({
            ...filter,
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
        }
    };

    const handleKeySortChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setKeySort(selectedOption);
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
            <div>
                <h1>Car Models</h1>
                <div className="document-list">
                    <p>Loading user permissions...</p>
                </div>
            </div>
        );
    }

    return (
        <div>

            <div className="d-flex justify-content-between align-items-center">
                <h1>Car Models</h1>
                {canEdit && (
                    <Button className='add-button' onClick={() => navigate('new')}>
                        Add Car Model
                    </Button>
                )}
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
              <Col md={2}>ID</Col>
              <Col md={3}>Name</Col>
              <Col md={2}>Brand</Col>
              <Col md={2}></Col>
            </Row>
          </ListGroup.Item>
          {carModels.length>0 && carModels.map((car) => (
            <ListGroup.Item 
              key={car.carModelId}
              onClick={() => navigate(`${car.carModelId}`)}
              >
              <Row className="align-items-center">
                <Col md={2} >{car.carModelId}</Col>
                <Col md={3} >{car.model}</Col>
                <Col md={2}>{car.brand}</Col>
                  <Col md={2} className='fileicon' role="button">
                      {canEdit && (
                          <span className='filesymbol' role="button" onClick={async (e) => {
                              e.stopPropagation();
                              await deleteCarModel(car.carModelId);
                          }}>
          <PiTrash size={22} />
      </span>
                      )}
                  </Col>

              </Row>
            </ListGroup.Item>
          ))}
            <ListGroup.Item className="document-list-empty" hidden={!loading && carModels.length > 0}>
                <Row>
                    <Col className="text-center" md={12}>
                        {loading ? "Loading models list..." : "No models available."}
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
                            <Form.Label>Brand</Form.Label>
                            <Form.Control
                                type="text"
                                value={brand}
                                onChange={(e) => setBrand(e.target.value)}
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Model</Form.Label>
                            <Form.Control
                                type="text"
                                value={model}
                                onChange={(e) => setModel(e.target.value)}
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Segment</Form.Label>
                            <Form.Control
                                type="text"
                                value={segment}
                                onChange={(e) => setSegment(e.target.value)}
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Engine Type</Form.Label>
                            <Select
                            options={engineTypeOptions}
                            value={engineType}
                            onChange={handleEngineTypeChange}/>
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Transmission Type</Form.Label>
                            <Select
                                options={transmissionTypeOptions}
                                value={transmissionType}
                                onChange={handleTransmissionTypeChange}/>
                        </Form.Group>

                        <Row>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Label>Min Cost per Day</Form.Label>
                                    <Form.Control
                                        type="number"
                                        value={minCostPerDay || ''}
                                        onChange={(e) => setMinCostPerDay(Number(e.target.value))}
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Label>Max Cost per Day</Form.Label>
                                    <Form.Control
                                        type="number"
                                        value={maxCostPerDay || ''}
                                        onChange={(e) => setMaxCostPerDay(Number(e.target.value))}
                                    />
                                </Form.Group>
                            </Col>
                        </Row>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="info" onClick={clearFilter}>
                        Clear
                    </Button>
                    <Button variant="light" onClick={() => setShow(false)}>
                        Close
                    </Button>
                    <Button onClick={applyFilters} variant="outline-warning">
                        Apply
                    </Button>
                </Modal.Footer>
            </Modal>
            <Modal show={showSort}>
                <Modal.Header closeButton>
                    <Modal.Title>Sort</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Label>Sort By</Form.Label>
                            <Select
                                options={[
                                    { value: 'brand', label: 'Brand' },
                                    { value: 'model', label: 'Model' },
                                    { value: 'segment', label: 'Segment' },
                                    { value: 'engineType', label: 'Engine Type' },
                                    { value: 'transmissionType', label: 'Transmission Type' },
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
                    <Button variant="light" onClick={() => setShowSort(false)}>
                        Close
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