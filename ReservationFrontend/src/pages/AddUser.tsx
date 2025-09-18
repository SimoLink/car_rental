import React, { useState } from 'react';
import { Form, Row, Col } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import API from '../service/API.ts';
import { User, Role } from '../utils/interfaces.ts';
import { HiArrowUturnLeft } from "react-icons/hi2";
import { LiaCheckCircle } from "react-icons/lia";
import '../style/form.css';

const AddUser: React.FC = () => {
    const navigate = useNavigate();
    const today = new Date();
    const minAge = 14;
    const maxDate = new Date(today.getFullYear() - minAge, today.getMonth(), today.getDate())
        .toISOString().slice(0,10);

    const [user, setUser] = useState<User>({
        name: '',
        email: '',
        phoneNumber: '',
        address: '',
        dateOfBirth: '',
        role: 'CUSTOMER',
        reliabilityScore: undefined,
        preferences: ''
    });

    const handleChange = (field: keyof User, value: string | number) => {
        setUser(prev => ({ ...prev, [field]: value }));
    };

    const handleSubmit = async () => {
        try {
            await API.addUser(user);
            toast.success("User created successfully!");
            navigate('/ui/users');
        } catch (error: unknown) {
            console.error(error);
            if (error instanceof Error) {
                toast.error(`Creation failed: ${error.message}`);
            } else {
                toast.error('An unknown error occurred.');
            }
        }
    };

    return (
        <div className="form-container">
            <h2 className="form-container-title">
                <HiArrowUturnLeft className="back-button" data-testid="back" onClick={() => navigate(-1)} />
                New User
                <LiaCheckCircle className="save-button-icon" data-testid="save" onClick={() => void handleSubmit()} />
            </h2>

            <Form>
                <Row>
                    <Col md={5}>
                        <Form.Group className="mb-3">
                            <Form.Label>Name</Form.Label>
                            <Form.Control
                                type="text"
                                value={user.name}
                                onChange={e => handleChange('name', e.target.value)}
                                placeholder="Enter name"
                                isInvalid={user.name === ''}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Name required
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Email</Form.Label>
                            <Form.Control
                                type="email"
                                value={user.email}
                                onChange={e => handleChange('email', e.target.value)}
                                placeholder="Enter email"
                                isInvalid={user.email !== '' && !user.email.includes('@')}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Email must contain '@'
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Phone Number</Form.Label>
                            <Form.Control
                                type="text"
                                value={user.phoneNumber}
                                onChange={e => handleChange('phoneNumber', e.target.value)}
                                placeholder="Enter phone number"
                                isInvalid={user.phoneNumber === ''}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Phone number required
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Address</Form.Label>
                            <Form.Control
                                type="text"
                                value={user.address}
                                onChange={e => handleChange('address', e.target.value)}
                                placeholder="Enter address"
                                isInvalid={user.address === ''}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Address required
                            </Form.Control.Feedback>
                        </Form.Group>
                    </Col>

                    <Col md={5}>
                        <Form.Group className="mb-3">
                            <Form.Label>Date of Birth</Form.Label>
                            <Form.Control
                                type="date"
                                value={user.dateOfBirth}
                                max={maxDate}
                                onChange={e => handleChange('dateOfBirth', e.target.value)}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                User must be at least 14 years old
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Role</Form.Label>
                            <Form.Select
                                value={user.role}
                                onChange={(e) => handleChange('role', e.target.value as Role)}
                            >
                                <option value="CUSTOMER">Customer</option>
                                <option value="STAFF">Staff</option>
                                <option value="FLEET_MANAGER">Fleet Manager</option>
                            </Form.Select>
                        </Form.Group>

                        {user.role === 'CUSTOMER' && (
                            <>


                                <Form.Group className="mb-3">
                                    <Form.Label>Preferences</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={user.preferences ?? ''}
                                        onChange={(e) => handleChange('preferences', e.target.value)}
                                        placeholder="e.g., email,sms"
                                    />
                                </Form.Group>
                            </>
                        )}
                    </Col>
                </Row>
            </Form>
        </div>
    );
};

export default AddUser;
