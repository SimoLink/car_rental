import {useEffect, useState} from 'react';
import { Form,Col,Row } from 'react-bootstrap';
import {useNavigate, useParams} from "react-router-dom";
import '../style/form.css';
import { PiNotePencilThin } from "react-icons/pi";
import { HiArrowUturnLeft } from "react-icons/hi2";
import { LiaCheckCircle } from "react-icons/lia";
import API from "../service/API.ts";
import { MaintenanceRecord, CreateMaintenancePayload } from '../utils/interfaces';
import {toast} from "react-toastify";

interface ApiError {
    message: string;
    status: number;
}

function Maintenance(props: { mode: string; }){

    const navigate = useNavigate();
    const {vehicleId, maintenanceId} = useParams();

    const [defectDescription, setDefectDescription] = useState<string | undefined>(undefined);
    const [maintenanceDescription, setMaintenanceDescription] = useState<string | undefined>(undefined);
    const [serviceDate, setServiceDate] = useState<string>('');
    const [endServiceDate, setEndServiceDate] = useState<string | undefined>(undefined);
    const [edit, setEdit] = useState(props.mode==='add');
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const loadData = async () => {
            try {
                if (props.mode === 'view' && maintenanceId) {
                    setLoading(true);
                    const maintenance: MaintenanceRecord | undefined = await API.getMaintenance(parseInt(maintenanceId));
                    if (!maintenance) return;
                    setDefectDescription(maintenance.defectDescription);
                    setMaintenanceDescription(maintenance.maintenanceDescription);
                    setServiceDate(maintenance.serviceDate);

                    setEndServiceDate(maintenance.endServiceDate);
                }
                setLoading(false);
            } catch (error: unknown) {
                console.error(error);
                if (typeof error === 'object' && error !== null && 'message' in error) {
                    toast.error(`Error: ${(error as ApiError).message}`);
                } else {
                    toast.error('An unknown error occurred.');
                }
            }
        }
        void loadData()
    }, [maintenanceId, props.mode]);

    const handleEditChange = () => {
        setEdit(!edit);
    }

    const handleSubmit = async () => {
        const payload: CreateMaintenancePayload = {
            vehicleId: parseInt(vehicleId!),
            defectDescription,
            maintenanceDescription,
            serviceDate,
            endServiceDate
        };

        if (!payload.serviceDate) {
            toast.error("Service Date is required.");
            return;
        }

        if (props.mode === 'add') {
            try {
                const createdMaintenance = await API.addMaintenance(payload);
                setEdit(false);
                toast.success("Maintenance record created successfully!");
                navigate(`/vehicles/${vehicleId}/maintenance/${createdMaintenance.maintenanceId}`);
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
                setEdit(false);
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

    const handleBack = () => navigate('..');

    return(
        <div className='form-container'>
            <h2 className='form-container-title'>
                <HiArrowUturnLeft className='back-button' data-testid='back' onClick={handleBack}/>
                {props.mode === 'view' ? `Maintenance #${maintenanceId} of vehicle #${vehicleId}` : `New Maintenance for vehicle #${vehicleId}`}
                {(props.mode === 'view' && !edit) && <PiNotePencilThin className='edit-button' data-testid="edit" onClick={handleEditChange}/>}
                {(props.mode === 'add' || edit) && <LiaCheckCircle className='save-button-icon' data-testid="save" onClick={handleSubmit}/>}
            </h2>
            {(!loading || props.mode==='add') && <Form>
                <Row>
                    <Col md={4}>
                        <Form.Group className="mb-3" controlId="formServiceDate">
                            <Form.Label>Service Date</Form.Label>
                            <Form.Control type="date" placeholder="Service Date" readOnly={props.mode==='view' && !edit}
                                          value={serviceDate} onChange={(event) => setServiceDate(event.target.value)} required/>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formMaintenanceDescription">
                            <Form.Label>Maintenance Description</Form.Label>
                            <Form.Control type="text" placeholder="Maintenance Description" readOnly={props.mode==='view' && !edit}
                                          value={maintenanceDescription || ''} onChange={(event) => setMaintenanceDescription(event.target.value)}/>
                        </Form.Group>
                    </Col>
                    <Col md={4}>
                        <Form.Group className="mb-3" controlId="formDefectDescription">
                            <Form.Label>Defect Description</Form.Label>
                            <Form.Control type="text" placeholder="Defect Description" readOnly={props.mode==='view' && !edit}
                                          value={defectDescription || ''} onChange={(event) => setDefectDescription(event.target.value)}/>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formEndServiceDate">
                            <Form.Label>Next Service Date</Form.Label> {/* Puoi lasciare l'etichetta così com'è per l'utente */}
                            <Form.Control
                                type="date"
                                placeholder="Next Service Date"
                                readOnly={props.mode==='view' && !edit}
                                value={endServiceDate || ''}
                                onChange={(event) => setEndServiceDate(event.target.value)}
                            />
                        </Form.Group>
                    </Col>
                </Row>
            </Form>}
        </div>
    )
}

export default Maintenance;