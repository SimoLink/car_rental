import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Form, Row, Col } from 'react-bootstrap';
import { toast } from 'react-toastify';
import API from '../service/API.ts';
import { User, Role } from '../utils/interfaces.ts';
import { HiArrowUturnLeft } from "react-icons/hi2";
import { LiaCheckCircle } from "react-icons/lia";
import '../style/form.css';
import { useUser } from './UserContext.tsx';


const UserEdit: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();
    const [user, setUser] = useState<User | null>(null);
    const { refreshUser } = useUser();

    useEffect(() => {
        const fetchUser = async () => {
            if (!id) return;
            try {
                const data = await API.getUser(id);
                setUser(data);
            } catch (error: unknown) {
                if (error instanceof Error) {
                    console.error(error);
                    toast.error(`Error: ${error.message}`);
                } else if (typeof error === 'object' && error !== null && 'message' in error && 'status' in error) {
                    const customError = error as { message: string; status: number };
                    toast.error(`Error: ${customError.message}\nCode: ${customError.status}`);
                } else {
                    console.error('Unknown error', error);
                    toast.error('An unknown error occurred.');
                }
            }

        };
        void fetchUser();
    }, [id]);

    const handleChange = (field: keyof User, value: string | number) => {
        if (user) {
            setUser(prev => prev ? { ...prev, [field]: value } : null);
        }
    };

    const handleSave = async () => {
        if (!user || !id) return;

        // 1. Crea una copia dell'oggetto utente per non modificare lo stato direttamente
        const payload: Partial<User> = { ...user };

        // 2. Se il ruolo non è CUSTOMER, rimuovi le proprietà specifiche del cliente
        if (payload.role !== 'CUSTOMER') {
            delete payload.reliabilityScore;
            delete payload.preferences;
        }

        try {
            // 3. Invia il payload "pulito" all'API
            await API.updateUser(id, payload);
            toast.success('User updated successfully!');
            await refreshUser();
            navigate(`/ui/users/${id}`);
        } catch (error: unknown) {
            if (error instanceof Error) {
                console.error(error);
                toast.error(`Error: ${error.message}`);
            } else if (typeof error === 'object' && error !== null && 'message' in error && 'status' in error) {
                const customError = error as { message: string; status: number };
                toast.error(`Error: ${customError.message}\nCode: ${customError.status}`);
            } else {
                console.error('Unknown error', error);
                toast.error('An unknown error occurred.');
            }
        }
    };
    if (!user) {
        return (
            <div className="text-center mt-5">
                <p>Loading user...</p>
            </div>
        );
    }

    return (
        <div className="form-container">
            <h2 className="form-container-title">
                <HiArrowUturnLeft className="back-button" data-testid="back" onClick={() => navigate(-1)} />
                Edit User #{id}
                <LiaCheckCircle className="save-button-icon" data-testid="save" onClick={() => void handleSave()} />
            </h2>

            <Form>
                <Row>
                    <Col md={5}>
                        <Form.Group className="mb-3">
                            <Form.Label>Name</Form.Label>
                            <Form.Control
                                type="text"
                                value={user.name}
                                onChange={(e) => handleChange('name', e.target.value)}
                                placeholder="Enter name"
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Email</Form.Label>
                            <Form.Control
                                type="email"
                                value={user.email}
                                onChange={(e) => handleChange('email', e.target.value)}
                                placeholder="Enter email"
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Phone Number</Form.Label>
                            <Form.Control
                                type="text"
                                value={user.phoneNumber}
                                onChange={(e) => handleChange('phoneNumber', e.target.value)}
                                placeholder="Enter phone number"
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Address</Form.Label>
                            <Form.Control
                                type="text"
                                value={user.address}
                                onChange={(e) => handleChange('address', e.target.value)}
                                placeholder="Enter address"
                            />
                        </Form.Group>
                    </Col>

                    <Col md={5}>
                        <Form.Group className="mb-3">
                            <Form.Label>Date of Birth</Form.Label>
                            <Form.Control
                                type="date"
                                value={user.dateOfBirth}
                                onChange={(e) => handleChange('dateOfBirth', e.target.value)}
                            />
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
                                <option value="MANAGER">Manager</option>

                            </Form.Select>
                        </Form.Group>

                        {user.role === 'CUSTOMER' && (
                            <>
                                <Form.Group className="mb-3">
                                    <Form.Label>Reliability Score</Form.Label>
                                    <Form.Control
                                        type="number"
                                        value={user.reliabilityScore ?? ''}
                                        onChange={(e) => handleChange('reliabilityScore', parseInt(e.target.value))}
                                    />
                                </Form.Group>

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

export default UserEdit;
