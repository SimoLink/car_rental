import {useEffect, useState} from 'react';
import { Form, Col, Row, Modal, Button, Table, Spinner } from 'react-bootstrap';
import {useLocation, useNavigate, useParams} from "react-router-dom";
import '../style/form.css';
import '../style/list.css';
import { PiNotePencilThin } from "react-icons/pi";
import { HiArrowUturnLeft } from "react-icons/hi2";
import { LiaCheckCircle } from "react-icons/lia";
import API from "../service/API.ts";
import {
    MaintenanceRecord,
    CreateMaintenancePayload,
    VehicleInt,
    VehicleStatus,
    vehicleStatusOptions
} from '../utils/interfaces';
import {toast} from "react-toastify";
import {useUser} from "./UserContext.tsx";
const getLocalTodaysDate = () => {
    const today = new Date();
    const pad = (num: number) => num.toString().padStart(2, '0');
    const year = today.getFullYear();
    const month = pad(today.getMonth() + 1);
    const day = pad(today.getDate());
    return `${year}-${month}-${day}`;
};

const formatDateToYYYYMMDD = (date: Date) => {
    const pad = (num: number) => num.toString().padStart(2, '0');
    const year = date.getFullYear();
    const month = pad(date.getMonth() + 1);
    const day = pad(date.getDate());
    return `${year}-${month}-${day}`;
};

interface ApiError {
    message: string;
    status: number;
}

function Maintenance(props: { mode: string; }){

    const navigate = useNavigate();
    const {maintenanceId} = useParams();
    const location = useLocation();
    const [vehicleId, setVehicleId] = useState<string>('');
    const [showVehicleModal, setShowVehicleModal] = useState(false);
    const [allVehicles, setAllVehicles] = useState<VehicleInt[]>([]);
    const [selectedVehicleIdentifier, setSelectedVehicleIdentifier] = useState<string>('');
    const [vehicleSearch, setVehicleSearch] = useState('');

    const [vehicleStatus, setVehicleStatus] = useState<VehicleStatus | undefined>(undefined);
    const [originalVehicleStatus, setOriginalVehicleStatus] = useState<VehicleStatus | undefined>(undefined);

    const [defectDescription, setDefectDescription] = useState<string | undefined>(undefined);
    const [maintenanceDescription, setMaintenanceDescription] = useState<string | undefined>(undefined);
    const [serviceDate, setServiceDate] = useState<string>('');
    const [endServiceDate, setEndServiceDate] = useState<string | undefined>(undefined);
    const [edit, setEdit] = useState(props.mode==='add');
    const [loading, setLoading] = useState(true);
    const { dbUser } = useUser();

    const userRole = dbUser?.role;
    const canEdit = userRole === "MANAGER" || userRole === "FLEET_MANAGER";

    useEffect(() => {
        setLoading(true);
        const loadData = async () => {
            try {
                if (props.mode === 'view' && maintenanceId) {
                    const maintenance: MaintenanceRecord | undefined = await API.getMaintenance(parseInt(maintenanceId));
                    if (!maintenance) return;

                    setVehicleId(maintenance.vehicleId.toString());
                    const vehicle = await API.getVehicle(maintenance.vehicleId);
                    if (vehicle) {
                        setSelectedVehicleIdentifier(`ID: ${vehicle.vehicleId} - ${vehicle.licensePlate}`);
                        setVehicleStatus(vehicle.status);
                        setOriginalVehicleStatus(vehicle.status);
                    }

                    setDefectDescription(maintenance.defectDescription);
                    setMaintenanceDescription(maintenance.maintenanceDescription);
                    setServiceDate(maintenance.serviceDate.substring(0, 10));
                    setEndServiceDate(maintenance.endServiceDate ? maintenance.endServiceDate.substring(0, 10) : undefined);

                } else if (props.mode === 'add') {
                    setServiceDate(getLocalTodaysDate());
                    const preselectedVehicleId = location.state?.vehicleId;
                    const preselectedVehicleIdentifier = location.state?.vehicleIdentifier;

                    if (preselectedVehicleId) {
                        setVehicleId(preselectedVehicleId);
                        const vehicle = await API.getVehicle(parseInt(preselectedVehicleId));
                        if (vehicle) {
                            setSelectedVehicleIdentifier(`ID: ${vehicle.vehicleId} - ${vehicle.licensePlate}`);
                            setVehicleStatus(vehicle.status);
                            setOriginalVehicleStatus(vehicle.status);
                        } else {
                            setSelectedVehicleIdentifier(preselectedVehicleIdentifier || `ID: ${preselectedVehicleId}`);
                        }
                    }
                }
            } catch (error: unknown) {
                console.error(error);
                if (typeof error === 'object' && error !== null && 'message' in error) {
                    toast.error(`Error: ${(error as ApiError).message}`);
                } else {
                    toast.error('An unknown error occurred.');
                }
            } finally {
                setLoading(false);
            }
        };

        void loadData();
    }, [maintenanceId, props.mode, location.state]);

    const openVehicleModal = async () => {
        try {
            const vehicles = await API.getAllVehicles(
                0,
                100,
                null,
                '',
                '',
                'licensePlate',
                'ASC'
            );

            if (vehicles) {
                setAllVehicles(vehicles);
            }
            setShowVehicleModal(true);
        } catch (error) {
            console.error("Failed to load vehicles:", error);
            toast.error("Failed to load vehicle list.");
        }
    };

    const handleEditChange = () => setEdit(!edit);

    const handleSubmit = async () => {
        if (!vehicleId) {
            toast.error("Vehicle ID is required.");
            return;
        }
        if (!serviceDate) {
            toast.error("Service Date is required.");
            return;
        }

        const formatLocalDateTime = (date: Date): string => {
            const pad = (num: number) => num.toString().padStart(2, '0');
            const year = date.getFullYear();
            const month = pad(date.getMonth() + 1);
            const day = pad(date.getDate());
            const hours = pad(date.getHours());
            const minutes = pad(date.getMinutes());
            return `${year}-${month}-${day}T${hours}:${minutes}`;
        };

        const todaysDateStr = getLocalTodaysDate();
        let serviceDateTime: string;

        if (serviceDate === todaysDateStr) {
            const safeNow = new Date(new Date().getTime() + 15 * 60000);

            serviceDateTime = formatLocalDateTime(safeNow);
        } else {
            serviceDateTime = `${serviceDate}T00:00:00`;
        }

        const payload: CreateMaintenancePayload = {
            vehicleId: parseInt(vehicleId),
            defectDescription,
            maintenanceDescription,
            serviceDate: serviceDateTime,
            endServiceDate: endServiceDate ? `${endServiceDate}T00:00:00` : undefined
        };

        const newStatus = vehicleStatus;

        if (props.mode === 'add') {
            try {
                await API.addMaintenance(payload);


                if (newStatus && newStatus !== originalVehicleStatus) {
                    await API.changeVehicleStatus(parseInt(vehicleId), newStatus);
                }

                setEdit(false);
                toast.success("Maintenance record created successfully!");
                navigate(`/ui/maintenance`);
            } catch (error: unknown) {
                console.error(error);
                if (typeof error === 'object' && error !== null && 'message' in error) {
                    toast.error(`Error: ${(error as ApiError).message}`);
                } else {
                    toast.error('An unknown error occurred.');
                }
            }
        } else {
            try {
                await API.updateMaintenance(parseInt(maintenanceId!), payload);

                if (newStatus && newStatus !== originalVehicleStatus) {
                    await API.changeVehicleStatus(parseInt(vehicleId), newStatus);
                }

                setEdit(false);
                setOriginalVehicleStatus(newStatus);
                toast.success("Maintenance record updated successfully!");
            } catch (error: unknown) {
                console.error(error);
                if (typeof error === 'object' && error !== null && 'message' in error) {
                    toast.error(`Error: ${(error as ApiError).message}`);
                } else {
                    toast.error('An unknown error occurred.');
                }
            }
        }
    }

    const handleStatusSelectChange = (event: React.ChangeEvent<HTMLSelectElement>) => {
        setVehicleStatus(event.target.value as VehicleStatus);
    };

    const handleBack = () => navigate(-1);

    const handleServiceDateChange = (newDate: string) => {
        setServiceDate(newDate);

        if (newDate) {
            try {
                const parts = newDate.split('-').map(Number);
                const localDate = new Date(parts[0], parts[1] - 1, parts[2]);

                localDate.setDate(localDate.getDate() + 1);

                setEndServiceDate(formatDateToYYYYMMDD(localDate));

            } catch (e) {
                console.error("Errore nell'impostare la data successiva:", e);
                setEndServiceDate(undefined);
            }
        } else {
            setEndServiceDate(undefined);
        }
    };

    const pageTitle = props.mode === 'add' ? 'New Maintenance' : `Maintenance #${maintenanceId}`;

    if (loading) {
        return (
            <div className="layout-container text-center mt-5">
                <Spinner animation="border" />
                <p>Loading maintenance data...</p>
            </div>
        );
    }


    return(
        <>
            <div className='form-container'>
                <div className='form-container-title'>
                    <div className='form-title-left'>
                        <HiArrowUturnLeft className='back-button' data-testid='back' onClick={handleBack}/>
                        <h2>{pageTitle}</h2>
                    </div>
                    <div className='form-title-actions'>
                        {(props.mode === 'view' && !edit && canEdit) &&
                            <PiNotePencilThin className='edit-button' data-testid="edit" onClick={handleEditChange}/>
                        }
                        {(props.mode === 'add' || edit) &&
                            <LiaCheckCircle className='save-button-icon' data-testid="save" onClick={handleSubmit}/>
                        }
                    </div>
                </div>

                <Form>
                    <Row>
                        <Col md={6}>
                            <Form.Group className="mb-3" controlId="formVehicleId">
                                <Form.Label>Vehicle</Form.Label>
                                {props.mode === 'add' ? (
                                    <div className="input-group">
                                        <Form.Control
                                            type="text"
                                            placeholder="Click 'Select' to choose a vehicle"
                                            readOnly
                                            value={selectedVehicleIdentifier}
                                            isInvalid={!vehicleId}
                                        />
                                        <Button
                                            variant="primary"
                                            onClick={openVehicleModal}
                                            disabled={props.mode !== 'add'}
                                        >
                                            Select
                                        </Button>
                                    </div>
                                ) : (
                                    <Form.Control
                                        type="text"
                                        readOnly
                                        value={selectedVehicleIdentifier}
                                    />
                                )}
                            </Form.Group>

                            <Form.Group className="mb-3" controlId="formServiceDate">
                                <Form.Label>Service Date</Form.Label>
                                <Form.Control type="date" placeholder="Service Date" readOnly={!edit}
                                              value={serviceDate} onChange={(event) => handleServiceDateChange(event.target.value)} required/>
                            </Form.Group>

                            <Form.Group className="mb-3" controlId="formEndServiceDate">
                                <Form.Label>End Service Date</Form.Label>
                                <Form.Control
                                    type="date"
                                    placeholder="End Service Date"
                                    readOnly={!edit}
                                    value={endServiceDate || ''}
                                    min={serviceDate}
                                    onChange={(event) => setEndServiceDate(event.target.value)}
                                />
                            </Form.Group>
                        </Col>

                        <Col md={6}>
                            {vehicleId && (
                                <Form.Group className="mb-3" controlId="formVehicleStatus">
                                    <Form.Label>Vehicle Status</Form.Label>
                                    <Form.Select
                                        value={vehicleStatus || ''}
                                        onChange={handleStatusSelectChange}
                                        disabled={!edit || !canEdit}
                                        aria-label="Select Vehicle Status"
                                    >
                                        <option value="" disabled>
                                            {!vehicleStatus ? "Loading..." : "Select status..."}
                                        </option>
                                        {vehicleStatusOptions.map(option => (
                                            <option key={option.value} value={option.value}>
                                                {option.label}
                                            </option>
                                        ))}
                                    </Form.Select>
                                </Form.Group>
                            )}

                            <Form.Group className="mb-3" controlId="formDefectDescription">
                                <Form.Label>Defect Description</Form.Label>
                                <Form.Control
                                    type="text"
                                    placeholder="Defect Description"
                                    readOnly={!edit}
                                    value={defectDescription || ''}
                                    onChange={(event) => setDefectDescription(event.target.value)}
                                />
                            </Form.Group>

                            <Form.Group className="mb-3" controlId="formMaintenanceDescription">
                                <Form.Label>Maintenance Description</Form.Label>
                                <Form.Control
                                    type="text"
                                    placeholder="Maintenance Description"
                                    readOnly={!edit}
                                    value={maintenanceDescription || ''}
                                    onChange={(event) => setMaintenanceDescription(event.target.value)}
                                />
                            </Form.Group>
                        </Col>
                    </Row>
                </Form>
            </div>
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
                        {allVehicles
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
                                                setVehicleId(vehicle.vehicleId.toString());
                                                setSelectedVehicleIdentifier(`ID: ${vehicle.vehicleId} - ${vehicle.licensePlate}`);
                                                setVehicleStatus(vehicle.status);
                                                setOriginalVehicleStatus(vehicle.status);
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
        </>
    );
}

export default Maintenance;

