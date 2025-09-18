import {useEffect, useState} from 'react';
import { Form,Col,Row } from 'react-bootstrap';
import {useNavigate, useParams} from "react-router-dom";
import '../style/form.css';
import Select from 'react-select';
import { PiNotePencilThin } from "react-icons/pi";
import { HiArrowUturnLeft } from "react-icons/hi2";
import { LiaCheckCircle } from "react-icons/lia";
import API from "../service/API.ts";
import { toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import {CarModel, engineTypeOptions, infotainmentOptionsList, transmissionTypeOptions, drivetrainOptions } from '../utils/interfaces.ts';
import {useUser} from "./UserContext.tsx";




function Model(props: { mode: string; }){




    const navigate = useNavigate();

    const {modelId} = useParams();

    const [edit, setEdit] = useState(props.mode==='add');
    const [model, setModel] = useState('');
    const [brand, setBrand] = useState('');
    const [modelYear, setModelYear] = useState(0);
    const [segment, setSegment] = useState('');
    const [numberOfDoors, setNumberOfDoors] = useState(2);
    const [seatingCapacity, setSeatingCapacity] = useState(1);
    const [luggageCapacity, setLuggageCapacity] = useState(1);
    const [category, setCategory] = useState('');
    const [engineType, setEngineType] = useState({value: '', label: '' });
    const [transmissionType, setTransmissionType] = useState({value: '', label: '' });
    const [drivetrain, setDrivetrain] = useState({value: '', label: '' });
    const [motorDisplacement, setMotorDisplacement] = useState(1);
    const [airConditioning, setAirConditioning] = useState({value: false, label: ''});
    const [infotainmentOptions, setInfotainmentOptions] = useState<{ value: string; label: string }[]>([]);
    const [safetyFeatures, setSafetyFeatures] = useState('');
    const [costPerDay, setCostPerDay] = useState(1);
    const [loading, setLoading] = useState(true);
    const user = useUser();
    const givenName = user?.principal?.attributes?.given_name;
    const canEdit = givenName === "Manager" || givenName === "Fleet";
    const minYear = 1900;
    const maxYear = new Date().getFullYear();
    const years = [];
    for (let y = maxYear; y >= minYear; y--) years.push(y);
    const isFormInvalid =
        brand.trim() === '' ||
        model.trim() === '' ||
        modelYear < 1900 ||
        modelYear > new Date().getFullYear() + 1 ||
        segment.trim().length < 1 ||
        segment.trim().length > 50 ||
        numberOfDoors < 2 ||
        numberOfDoors > 6 ||
        seatingCapacity < 1 ||
        seatingCapacity > 10 ||
        luggageCapacity < 0 ||
        luggageCapacity > 1000 ||
        category.trim().length < 2 ||
        category.trim().length > 50 ||
        engineType.value === '' ||
        transmissionType.value === '' ||
        drivetrain.value === '' ||
        motorDisplacement < 50 ||
        motorDisplacement > 9999 ||
        (airConditioning.value !== true && airConditioning.value !== false) ||
        infotainmentOptions.length === 0 ||
        safetyFeatures.length > 100 ||
        costPerDay < 1 ||
        costPerDay > 10000;


    useEffect(() => {
        const loadData = async() =>{
            setLoading(true);
            try{
                if(props.mode==='view'){
                    const carModel: CarModel | undefined = await API.getCarModel(modelId as unknown as number);
                    if(!carModel) return;
                    setModel(carModel.model);
                    setBrand(carModel.brand);
                    setModelYear(carModel.modelYear);
                    setSegment(carModel.segment);
                    setNumberOfDoors(carModel.numberOfDoors);
                    setSeatingCapacity(carModel.seatingCapacity);
                    setLuggageCapacity(carModel.luggageCapacity);
                    setCategory(carModel.category);
                    setEngineType({value: carModel.engineType, label: carModel.engineType});
                    setTransmissionType({value: carModel.transmissionType, label: carModel.transmissionType});
                    setDrivetrain({value: carModel.drivetrain, label: carModel.drivetrain});
                    setMotorDisplacement(carModel.motorDisplacement || 0);
                    setAirConditioning({value: carModel.airConditioning, label: carModel.airConditioning ? 'Yes' : 'No'});
                    setInfotainmentOptions(carModel.infotainmentOptions.map((option) => ({value: option, label: option})));
                    setSafetyFeatures(carModel.safetyFeatures.join(','));
                    setCostPerDay(carModel.costPerDay);
                }
                setLoading(false)
            }
            catch (error: any) {
                console.error(error);

                toast.error(`Error: ${error.message}\nCode: ${error.status}`);
            }
        }
        void loadData()
    }, [modelId, props.mode]);

    const handleEditChange = () => {
        setEdit(!edit);
    }

    const handleSubmit = () => {
        if (isFormInvalid) {
            toast.error('Please fix all errors before submitting.');
            return;
        }
        const newCarModel: CarModel = {
            carModelId: modelId ? parseInt(modelId) : 1,
            brand: brand,
            model: model,
            modelYear: modelYear,
            segment: segment,
            numberOfDoors: numberOfDoors,
            seatingCapacity: seatingCapacity,
            luggageCapacity: luggageCapacity,
            category: category,
            engineType: engineType.value,
            transmissionType: transmissionType.value,
            drivetrain: drivetrain.value,
            motorDisplacement: motorDisplacement,
            airConditioning: airConditioning.value,
            infotainmentOptions: infotainmentOptions.map((option) => option.value),
            safetyFeatures: safetyFeatures.split(','),
            costPerDay: costPerDay
        }
        if(props.mode==='add'){
            API.addCarModel(newCarModel)
                .then(() => {
                    toast.success('Car Model added successfully');
                })
                .catch((error: any) => {
                    console.error(error);
                    toast.error(`Error: ${error.message}\nCode: ${error.status}`);
                });
        }else if(props.mode==='view'){
            API.updateCarModel(modelId as unknown as number, newCarModel)
                .then(() => {
                    toast.success('Car Model updated successfully');
                })
                .catch((error: any) => {
                    console.error(error);
                    toast.error(`Error: ${error.message}\nCode: ${error.status}`);
                });
        }

        setEdit(false);
    };


    const handleAirConditioningChange = (selectedOption: any) => {
        setAirConditioning(selectedOption);
    }

    const handleDrivetrainChange = (selectedOption: any) => {
        setDrivetrain(selectedOption);
    }


    const handleTransmissionTypeChange = (selectedOption: any) => {
        setTransmissionType(selectedOption);
    }


    return(
        <div className='form-container'>
            <h2 className='form-container-title'>
                <HiArrowUturnLeft className='back-button' data-testid='back' onClick={()=>navigate(-1)}/>
                {props.mode==='view' ? model : 'New Model'}
                {(props.mode === 'view' && !edit && !loading && canEdit) && <PiNotePencilThin className='edit-button' data-testid="edit" onClick={() => handleEditChange() }/>}
                {(props.mode === 'add' || edit && !loading) && <LiaCheckCircle
                    className='save-button-icon'
                    data-testid="save"
                    onClick={() => !loading && handleSubmit()}
                    style={{ opacity: isFormInvalid ? 0.5 : 1, pointerEvents: isFormInvalid ? 'none' : 'auto' }}/>

                }
            </h2>
            {(!loading || props.mode==='add')  && <Form>
                <Row>
                    <Col md = {4}>
                        <Form.Group className="mb-3" controlId="formBrand">
                            <Form.Label>Brand</Form.Label>
                            <Form.Control
                                type="text"
                                placeholder="Brand"
                                readOnly={props.mode === 'view' && !edit}
                                value={brand}
                                onChange={e => setBrand(e.target.value)}
                                isInvalid={brand.trim() === ''}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Brand required
                            </Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formModel">
                            <Form.Label>Model</Form.Label>
                            <Form.Control
                                type="text"
                                placeholder="Model"
                                readOnly={props.mode === 'view' && !edit}
                                value={model}
                                onChange={e => setModel(e.target.value)}
                                isInvalid={model.trim() === ''}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Model required
                            </Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formModelYear">
                            <Form.Label>Model Year</Form.Label>
                            <Form.Select
                                value={modelYear}
                                disabled={props.mode === 'view' && !edit}
                                onChange={e => setModelYear(parseInt(e.target.value))}
                                isInvalid={modelYear < 1900 || modelYear > new Date().getFullYear()}
                                required
                            >
                                <option value="">Select Year</option>
                                {years.map(year => (
                                    <option key={year} value={year}>{year}</option>
                                ))}
                            </Form.Select>
                            <Form.Control.Feedback type="invalid">
                                Year must be between 1900 and {new Date().getFullYear()}
                            </Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formSegment">
                            <Form.Label>Segment</Form.Label>
                            <Form.Control
                                type="text"
                                placeholder="Segment"
                                readOnly={props.mode === 'view' && !edit}
                                value={segment}
                                onChange={e => setSegment(e.target.value)}
                                isInvalid={segment.trim().length < 1 || segment.trim().length > 50}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Segment required (1-50 chars)
                            </Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formNumberOfDoors">
                            <Form.Label>Number of Doors</Form.Label>
                            <Form.Control
                                type="number"
                                min={2}
                                max={6}
                                value={numberOfDoors}
                                readOnly={props.mode === 'view' && !edit}
                                onChange={e => setNumberOfDoors(parseInt(e.target.value) || 0)}
                                isInvalid={numberOfDoors < 2 || numberOfDoors > 6}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Must be 2-6
                            </Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formSeatingCapacity">
                            <Form.Label>Seating Capacity</Form.Label>
                            <Form.Control
                                type="number"
                                min={1}
                                max={10}
                                placeholder="Seating Capacity"
                                readOnly={props.mode === 'view' && !edit}
                                value={seatingCapacity}
                                onChange={e => setSeatingCapacity(parseInt(e.target.value) || 0)}
                                isInvalid={seatingCapacity < 1 || seatingCapacity > 10}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Seating capacity must be 1–10
                            </Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formLuggageCapacity">
                            <Form.Label>Luggage Capacity</Form.Label>
                            <Form.Control
                                type="number"
                                placeholder="Luggage Capacity"
                                readOnly={props.mode === 'view' && !edit}
                                value={luggageCapacity}
                                onChange={e => setLuggageCapacity(parseInt(e.target.value) || 0)}
                                isInvalid={luggageCapacity < 0 || luggageCapacity > 1000}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Luggage capacity must be 0–1000
                            </Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formCategory">
                            <Form.Label>Category</Form.Label>
                            <Form.Control
                                type="text"
                                placeholder="Category"
                                readOnly={props.mode === 'view' && !edit}
                                value={category}
                                onChange={e => setCategory(e.target.value)}
                                isInvalid={category.trim().length < 2 || category.trim().length > 50}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Category required (2-50 chars)
                            </Form.Control.Feedback>
                        </Form.Group>
                    </Col>

                    <Col md = {4}>
                        <Form.Group className="mb-3" controlId="formEngineType">
                            <Form.Label>Engine Type</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                value={engineType}
                                options={engineTypeOptions}
                                placeholder="Select Engine Type"
                                onChange={option => setEngineType(option ?? { value: '', label: '' })}
                                isDisabled={!edit && props.mode !== 'add'}
                                styles={{
                                    control: base => ({
                                        ...base,
                                        borderColor: engineType.value === '' ? 'red' : base.borderColor
                                    })
                                }}
                            />
                            {engineType.value === '' &&
                                <div className="invalid-feedback" style={{ display: "block" }}>Required</div>}
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formTransmissionType">
                            <Form.Label>Transmission Type</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                value={transmissionType}
                                options={transmissionTypeOptions}
                                placeholder="Select Transmission Type"
                                onChange={handleTransmissionTypeChange}
                                isDisabled={!edit && props.mode !== 'add'}
                                styles={{
                                    control: base => ({
                                        ...base,
                                        borderColor: transmissionType.value === '' ? 'red' : base.borderColor
                                    })
                                }}
                            />
                            {transmissionType.value === '' &&
                                <div className="invalid-feedback" style={{ display: "block" }}>
                                    Transmission Type required
                                </div>
                            }
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formDrivetrain">
                            <Form.Label>Drivetrain</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                value={drivetrain}
                                options={drivetrainOptions}
                                placeholder="Select Drivetrain"
                                onChange={handleDrivetrainChange}
                                isDisabled={!edit && props.mode !== 'add'}
                                styles={{
                                    control: base => ({
                                        ...base,
                                        borderColor: drivetrain.value === '' ? 'red' : base.borderColor
                                    })
                                }}
                            />
                            {drivetrain.value === '' && (
                                <div className="invalid-feedback" style={{ display: "block" }}>
                                    Drivetrain required
                                </div>
                            )}
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formMotorDisplacement">
                            <Form.Label>Motor Displacement</Form.Label>
                            <Form.Control
                                type="number"
                                placeholder="Motor Displacement"
                                readOnly={props.mode === 'view' && !edit}
                                value={motorDisplacement}
                                onChange={e => setMotorDisplacement(parseInt(e.target.value) || 0)}
                                isInvalid={motorDisplacement < 50 || motorDisplacement > 9999}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Motor Displacement must be 50–9999
                            </Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formAirConditioning">
                            <Form.Label>Air Conditioning</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                value={airConditioning}
                                options={[
                                    { value: true, label: 'Yes' },
                                    { value: false, label: 'No' }
                                ]}
                                placeholder="Air Conditioning"
                                onChange={handleAirConditioningChange}
                                isDisabled={!edit && props.mode !== 'add'}
                                styles={{
                                    control: base => ({
                                        ...base,
                                        borderColor: airConditioning.value !== true && airConditioning.value !== false
                                            ? 'red'
                                            : base.borderColor
                                    })
                                }}
                            />
                            {(airConditioning.value !== true && airConditioning.value !== false) && (
                                <div className="invalid-feedback" style={{ display: "block" }}>
                                    Select if air conditioning is present
                                </div>
                            )}
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formInfotainmentOptions">
                            <Form.Label>Infotainment Options</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                isMulti
                                value={infotainmentOptions}
                                options={infotainmentOptionsList}
                                placeholder="Select Infotainment Options"
                                onChange={options => setInfotainmentOptions(options ? [...options] : [])}
                                isDisabled={!edit && props.mode !== 'add'}
                                styles={{
                                    control: base => ({
                                        ...base,
                                        borderColor: infotainmentOptions.length === 0 ? 'red' : base.borderColor
                                    })
                                }}
                            />
                            {infotainmentOptions.length === 0 &&
                                <div className="invalid-feedback" style={{ display: "block" }}>Select at least one option</div>}
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formSafetyFeatures">
                            <Form.Label>Safety Features</Form.Label>
                            <Form.Control
                                type="text"
                                placeholder="Safety Features"
                                readOnly={props.mode === 'view' && !edit}
                                value={safetyFeatures}
                                onChange={e => setSafetyFeatures(e.target.value)}
                                isInvalid={safetyFeatures.length > 100}
                            />
                            <Form.Control.Feedback type="invalid">
                                Insert safety features (max 100 chars)
                            </Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3" controlId="formCostPerDay">
                            <Form.Label>Cost Per Day</Form.Label>
                            <Form.Control
                                type="number"
                                placeholder="Cost Per Day"
                                readOnly={props.mode === 'view' && !edit}
                                value={costPerDay}
                                onChange={e => setCostPerDay(parseInt(e.target.value) || 0)}
                                isInvalid={costPerDay < 1 || costPerDay > 10000}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Cost per day must be between 1 and 10000
                            </Form.Control.Feedback>
                        </Form.Group>
                    </Col>
                </Row>
            </Form>}
        </div>
    )
}

export default Model;