import {useEffect, useState} from 'react';
import { Form,Col,Row } from 'react-bootstrap';
import {useNavigate, useParams} from "react-router-dom";
import '../style/form.css';
import { PiNotePencilThin } from "react-icons/pi";
import { HiArrowUturnLeft } from "react-icons/hi2";
import { LiaCheckCircle } from "react-icons/lia";
import API from "../service/API.ts";
import {MaintenanceRecord} from '../utils/interfaces';
import {toast} from "react-toastify";

function Maintenance(props: { mode: string; }){

    const navigate = useNavigate();

    const {vehicleId,maintenanceId} = useParams();

    const [defectDescription, setDefectDescription] = useState<string | undefined>(undefined);
    const [maintenanceDescription, setMaintenanceDescription] = useState<string | undefined>(undefined);
    const [serviceDate, setServiceDate] = useState<string>('');
    const [nextServiceDate, setNextServiceDate] = useState<string | undefined>(undefined);
    const [edit, setEdit] = useState(props.mode==='add');
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const loadData = async () => {
            try {
                if (props.mode === 'view') {
                    setLoading(true);
                    const maintenance: MaintenanceRecord | undefined = await API.getMaintenance(vehicleId as unknown as number, maintenanceId as unknown as number);
                    if (!maintenance)
                        return;
                    setDefectDescription(maintenance.defectDescription);
                    setMaintenanceDescription(maintenance.maintenanceDescription);
                    setServiceDate(maintenance.serviceDate);
                    setNextServiceDate(maintenance.nextServiceDate);
                }
                setLoading(false);
            } catch (error: unknown) {
                console.error(error);
                if (error instanceof Error) {
                    toast.error(`Error: ${error.message}`);
                } else {
                    toast.error('An unknown error occurred.');
                }
            }
        }
        void loadData()
    }, [maintenanceId, props.mode, vehicleId]);

    const handleEditChange = () => {
        setEdit(!edit);
    }

    const handleSubmit = async () => {
        const newMain: MaintenanceRecord = {
            maintenanceId: props.mode === 'add' ? 0 : (maintenanceId as unknown as number),
            vehicleId: vehicleId as unknown as number,
            defectDescription,
            maintenanceDescription,
            serviceDate,
            nextServiceDate
        };
        if (props.mode === 'add') {
            try {
                await API.addMaintenance(vehicleId as unknown as number, newMain);
                setEdit(false);
                navigate('../vehicles/' + vehicleId + '/maintenance');
            } catch (error: unknown) {
                console.error(error);
                if (error instanceof Error) {
                    toast.error(`Error: ${error.message}`);
                } else {
                    toast.error('Next Service Date must be after Service Date');
                }
            }
        } else {
            try {
                await API.updateMaintenance(vehicleId as unknown as number, newMain);
                setEdit(false);
            } catch (error: unknown) {
                console.error(error);
                if (error instanceof Error) {
                    toast.error(`Error: ${error.message}`);
                } else {
                    toast.error('An unknown error occurred.');
                }
            }
        }
    }

    return(
        <div className='form-container'>
            <h2 className='form-container-title'>
                <HiArrowUturnLeft className='back-button' data-testid='back' onClick={() => navigate('../vehicles/' + vehicleId + '/maintenance')}/>
                {props.mode === 'view' ? `Maintenance n:${maintenanceId} of vehicle n: ${vehicleId}` : 'New Maintenance'}
                {(props.mode === 'view' && !edit) && <PiNotePencilThin className='edit-button' data-testid="edit" onClick={() => handleEditChange() }/>}
                {(props.mode === 'add' || edit) && <LiaCheckCircle className='save-button-icon' data-testid="save" onClick={() => handleSubmit() }/>}
            </h2>
            {(!loading || props.mode==='add') && <Form>
                <Row>
                    <Col md={4}>
                        <Form.Group className="mb-3" controlId="formServiceDate">
                            <Form.Label>Service Date</Form.Label>
                            <Form.Control type="date" placeholder="Service Date" readOnly={props.mode==='view' && !edit}
                                          value={serviceDate} onChange={(event) => setServiceDate(event.target.value)}/>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formMaintenanceDescription">
                            <Form.Label>Maintenance Description</Form.Label>
                            <Form.Control type="text" placeholder="Maintenance Description" readOnly={props.mode==='view' && !edit}
                                          value={maintenanceDescription} onChange={(event) => setMaintenanceDescription(event.target.value)}/>
                        </Form.Group>
                    </Col>
                    <Col md={4}>
                        <Form.Group className="mb-3" controlId="formDefectDescription">
                            <Form.Label>Defect Description</Form.Label>
                            <Form.Control type="text" placeholder="Defect Description" readOnly={props.mode==='view' && !edit}
                                          value={defectDescription} onChange={(event) => setDefectDescription(event.target.value)}/>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formNextServiceDate">
                            <Form.Label>Next Service Date</Form.Label>
                            <Form.Control type="date" placeholder="Next Service Date" readOnly={props.mode==='view' && !edit}
                                          value={nextServiceDate} onChange={(event) => setNextServiceDate(event.target.value)}/>
                        </Form.Group>
                    </Col>
                </Row>
            </Form>}
        </div>
    )
}

export default Maintenance;
