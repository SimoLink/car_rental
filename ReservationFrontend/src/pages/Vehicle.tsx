import {useEffect, useState} from 'react';
import { Form,Col,Row, Button, Spinner } from 'react-bootstrap';
import {useNavigate, useParams} from "react-router-dom";
import '../style/form.css';
import '../style/list.css';
import Select from 'react-select';
import { PiNotePencilThin } from "react-icons/pi";
import { HiArrowUturnLeft } from "react-icons/hi2";
import { LiaCheckCircle } from "react-icons/lia";
import API from "../service/API.ts";
import {VehicleInt,CarModel,vehicleStatusOptions} from '../utils/interfaces';
import {toast} from "react-toastify";
import {useUser} from "./UserContext.tsx";

function Vehicle(props: { mode: string; }){

    const {vehicleId} = useParams()
    const navigate = useNavigate();
    const [edit, setEdit] = useState(props.mode === 'add');
    const [model, setModel] = useState<{value:undefined | number, label: string}>({value:undefined, label:''});
    const [licensePlate, setLicensePlate] = useState('');
    const [vin, setVin] = useState('');
    const [status, setStatus] = useState({value:'AVAILABLE', label:'Available'});
    const [kilometresTravelled, setKilometresTravelled] = useState(0);
    const [pendingCleaningOrRepairs, setPendingCleaningOrRepairs] = useState({value:false, label:'No'});
    const [carModels, setCarModels] = useState<CarModel[]>([]);
    const [errors, setErrors] = useState<{ model?: string; licensePlate?: string; vin?: string; kilometresTravelled?: string }>({});
    const [loading, setLoading] = useState(true);
    const { dbUser } = useUser();

    const userRole = dbUser?.role;
    const canEdit = userRole === "FLEET_MANAGER";

    useEffect(() => {
        const loadData = async() =>{
            try{
                setLoading(true)
                const cars = await API.getAllCarModels(0,100,'','','','','',null,null,'');
                if (!cars) return;

                if(props.mode==='view'){
                    const vehicle: VehicleInt | undefined = await API.getVehicle(vehicleId as unknown as number);
                    if(!vehicle) return;
                    const id = cars.find((car: { model: string; }) => car.model === vehicle.carModel)?.carModelId;
                    setModel({value:id, label:vehicle.carModel});
                    setVin(vehicle.vin)
                    setLicensePlate(vehicle.licensePlate)
                    setKilometresTravelled(vehicle.kilometresTravelled)
                    setStatus({value:vehicle.status, label:vehicle.status})
                    setPendingCleaningOrRepairs({value:vehicle.pendingCleaningOrRepairs, label:vehicle.pendingCleaningOrRepairs ? 'Yes' : 'No'})
                }

                setCarModels(cars)
                setLoading(false)
            }
            catch (error: unknown) {
                console.error(error);

                if (error instanceof Error) {
                    toast.error(`Error: ${error.message}`);
                } else if (
                    typeof error === 'object' &&
                    error !== null &&
                    'message' in error &&
                    'status' in error
                ) {
                    const err = error as { message: string; status: number };
                    toast.error(`Error: ${err.message}\nCode: ${err.status}`);
                } else {
                    toast.error("Error: unknown error.");
                }
            }

        }
        void loadData()
    }, [props.mode, vehicleId]);

    const handleEditChange = () => {
        setEdit(!edit);
    }

    const validateForm = () => {
        const newErrors: { model?: string; licensePlate?: string; vin?: string; kilometresTravelled?: string } = {};
        if (!model.value) {
            newErrors.model = "Please select a model.";
        }
        if (!licensePlate) {
            newErrors.licensePlate = "Please enter a license plate.";
        }
        if (!vin) {
            newErrors.vin = "Please enter a VIN.";
        }
        if (kilometresTravelled < 0) {
            newErrors.kilometresTravelled = "Kilometres travelled cannot be negative.";
        }
        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    }

    const handleSubmit = async () => {
        if (!validateForm()) return;

        if(props.mode === 'add') {
            const newVehicle = {
                carModelId: model.value,
                vin: vin,
                vehicleLicencePlate: licensePlate,
                kilometresTravelled: kilometresTravelled
            }
            try {
                await API.addVehicle(newVehicle);
                setEdit(false);
                toast.success("Vehicle created successfully!");
                navigate(`/ui/vehicles`);
            }catch (error: unknown) {
                console.error(error);

                if (error instanceof Error) {
                    toast.error(`Error: ${error.message}`);
                } else if (
                    typeof error === 'object' &&
                    error !== null &&
                    'message' in error &&
                    'status' in error
                ) {
                    const err = error as { message: string; status: number };
                    toast.error(`Error: ${err.message}\nCode: ${err.status}`);
                } else {
                    toast.error("Error: unknown error.");
                }
            }

        }else {
            const changedVehicle = {
                status: status.value,
                kilometresTravelled: kilometresTravelled,
                pendingCleaningOrRepairs: pendingCleaningOrRepairs.value
            }
            try {
                await API.updateVehicle(vehicleId as unknown as number, changedVehicle)
                setEdit(false)
                toast.success("Vehicle updated successfully!");
            } catch (error: unknown) {
                console.error(error);

                if (error instanceof Error) {
                    toast.error(`Error: ${error.message}`);
                } else if (
                    typeof error === 'object' &&
                    error !== null &&
                    'message' in error &&
                    'status' in error
                ) {
                    const err = error as { message: string; status: number };
                    toast.error(`Error: ${err.message}\nCode: ${err.status}`);
                } else {
                    toast.error("Error: unknown error.");
                }
            }


        }
    }

    const handleStatusChange = (selectedOption: any) => {
        setStatus(selectedOption);
    }

    const handlePendingCleaningOrRepairsChange = (selectedOption: any) => {
        setPendingCleaningOrRepairs(selectedOption);
    }

    const handleModelChange = (selectedOption: any) => {
        setModel(selectedOption);
    }

    const handleGoToMaintenance = () => {
        const vehicleIdentifier = `ID: ${vehicleId} - ${licensePlate}`;

        navigate('/ui/maintenance', {
            state: {
                preselectedVehicleId: vehicleId,
                preselectedVehicleIdentifier: vehicleIdentifier
            }
        });
    };

    if (loading && props.mode === 'view') {
        return (
            <div className="layout-container text-center mt-5">
                <Spinner animation="border" />
                <p>Loading vehicle data...</p>
            </div>
        );
    }

    return(
        <div className='form-container'>
            <div className='form-container-title'>
                <div className='form-title-left'>
                    <HiArrowUturnLeft className='back-button' data-testid='back' onClick={()=>navigate(-1)}/>
                    <h2>{props.mode==='view' ? model.label : 'New Vehicle'}</h2>
                </div>
                <div className='form-title-actions'>
                    {(props.mode === 'view' && !edit && !loading && canEdit) &&
                        <PiNotePencilThin className='edit-button' data-testid="edit" onClick={() => handleEditChange() }/>
                    }
                    {(edit && !loading) &&
                        <LiaCheckCircle className='save-button-icon' data-testid="save" onClick={() => void handleSubmit() }/>
                    }
                </div>
            </div>

            {(!loading || props.mode==='add')  && <Form>
                <Row>
                    <Col md={6}>
                        <Form.Group className="mb-3" controlId="formModel">
                            <Form.Label>Model</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                value={model}
                                options={carModels.map((car) => ({ value: car.carModelId, label: car.model }))}
                                placeholder="Model"
                                onChange={handleModelChange}
                                isDisabled={props.mode !== 'add'}
                            />
                            {errors.model && <div className="invalid-feedback" style={{ display: "block" }}>{errors.model}</div>}
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formLicensePlate">
                            <Form.Label>License Plate</Form.Label>
                            <Form.Control type="text" placeholder="License Plate" readOnly={props.mode!== 'add'}
                                          value={licensePlate} onChange={(event) => setLicensePlate(event.target.value)}/>
                            {errors.licensePlate && <div className="invalid-feedback" style={{ display: "block" }}>{errors.licensePlate}</div>}
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="forVin">
                            <Form.Label>VIN</Form.Label>
                            <Form.Control type="text" placeholder="VIN" readOnly={props.mode!== 'add'}
                                          value={vin} onChange={(event) => setVin(event.target.value)}/>
                            {errors.vin && <div className="invalid-feedback" style={{ display: "block" }}>{errors.vin}</div>}
                        </Form.Group>
                        {(props.mode==='view' && !edit) && (<Button className="view-button" onClick={() => navigate(`notes`)}>
                            Note List
                        </Button>)}
                    </Col>
                    <Col md={6}>
                        <Form.Group className="mb-3" controlId="formKilometresTravelled">
                            <Form.Label>Kilometres Travelled</Form.Label>
                            <Form.Control type="number" placeholder="Kilometres Travelled" readOnly={!edit}
                                          value={kilometresTravelled}  onChange={(event) => setKilometresTravelled(parseInt(event.target.value))}/>
                            {errors.kilometresTravelled && <div className="invalid-feedback" style={{ display: "block" }}>{errors.kilometresTravelled}</div>}
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formStatus">
                            <Form.Label>Status</Form.Label>
                            <Select<{ value: string; label: string }>
                                classNamePrefix="custom-select"
                                value={status}
                                options={vehicleStatusOptions}
                                placeholder="Select Status"
                                onChange={handleStatusChange}
                                isDisabled={!(props.mode == 'view' && edit)}
                            >
                            </Select>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formPendingCleaningOrRepairs">
                            <Form.Label>Pending Cleaning or Repairs</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                value={pendingCleaningOrRepairs}
                                options={[{value: true, label: 'Yes'}, {value: false, label: 'No'}]}
                                placeholder="Pending Cleaning or Repairs"
                                onChange={handlePendingCleaningOrRepairsChange}
                                isDisabled={!(props.mode == 'view' && edit)}
                            >
                            </Select>
                        </Form.Group>
                        {(props.mode === 'view' && !edit) &&
                            <Button className="view-button" onClick={handleGoToMaintenance}>
                                Maintenance List
                            </Button>
                        }
                    </Col>
                </Row>
            </Form>}
        </div>
    )
}

export default Vehicle;
