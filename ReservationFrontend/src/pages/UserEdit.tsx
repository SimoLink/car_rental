import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Form, Row, Col, Spinner } from 'react-bootstrap';
import { toast } from 'react-toastify';
import API from '../service/API.ts';
import { User } from '../utils/interfaces.ts';
import { HiArrowUturnLeft } from "react-icons/hi2";
import { LiaCheckCircle } from "react-icons/lia";
import '../style/form.css';
import '../style/list.css';
import { useUser } from './UserContext.tsx';

type FormErrors = {
    [key: string]: string | undefined;
    name?: string;
    firstName?: string;
    lastName?: string;
    phoneNumber?: string;
    address?: string;
    dateOfBirth?: string;
};

const UserEdit: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();
    const [user, setUser] = useState<User | null>(null);
    const [loading, setLoading] = useState(true);

    const [isFirstConfig, setIsFirstConfig] = useState(false);
    const [firstName, setFirstName] = useState('');
    const [lastName, setLastName] = useState('');

    const [errors, setErrors] = useState<FormErrors>({});
    const { refreshUser } = useUser();

    useEffect(() => {
        const fetchUser = async () => {
            if (!id) return;
            setLoading(true);
            try {
                const data = await API.getUser(id);
                setUser(data);

                if (!data.name || data.name.trim() === '') {
                    setIsFirstConfig(true);
                } else {
                    const nameParts = data.name.split(' ');
                    const first = nameParts[0] || '';
                    const last = nameParts.slice(1).join(' ') || '';
                    setFirstName(first);
                    setLastName(last);
                }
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
            } finally {
                setLoading(false);
            }
        };
        void fetchUser();
    }, [id]);

    useEffect(() => {
        if (user) {
            const fullName = `${firstName.trim()} ${lastName.trim()}`.trim();
            setUser(currentUser => currentUser ? { ...currentUser, name: fullName } : null);
        }
    }, [firstName, lastName]);

    const validateForm = (): boolean => {
        if (!user) return false;

        const newErrors: FormErrors = {};

        if (!firstName.trim()) {
            newErrors.firstName = 'First name is required.';
        }
        if (!lastName.trim()) {
            newErrors.lastName = 'Last name is required.';
        }

        const phoneRegex = /^\+?([0-9\s-()]+)$/;
        if (!user.phoneNumber || user.phoneNumber.trim() === '') {
            newErrors.phoneNumber = 'Phone number is required.';
        } else if (!phoneRegex.test(user.phoneNumber)) {
            newErrors.phoneNumber = 'Please enter a valid phone number.';
        } else if (user.phoneNumber.replace(/\D/g, '').length < 7) {
            newErrors.phoneNumber = 'The phone number seems too short.';
        }

        if (!user.address || user.address.trim() === '') {
            newErrors.address = 'Address is required.';
        }
        if (!user.dateOfBirth) {
            newErrors.dateOfBirth = 'Date of birth is required.';
        } else {
            const selectedDate = new Date(user.dateOfBirth);
            const today = new Date();
            today.setHours(0, 0, 0, 0);

            if (selectedDate > today) {
                newErrors.dateOfBirth = 'Date of birth cannot be in the future.';
            } else if (selectedDate.getFullYear() < 1900) {
                newErrors.dateOfBirth = 'Date of birth is invalid.';
            }
        }

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const handleChange = (field: keyof User, value: string | number) => {
        if (user) {
            setUser(prev => prev ? { ...prev, [field]: value } : null);
            if (errors[field as keyof FormErrors]) {
                setErrors(prevErrors => {
                    const newErrors = { ...prevErrors };
                    delete newErrors[field as keyof FormErrors];
                    return newErrors;
                });
            }
        }
    };

    const handleSave = async () => {
        if (!user || !id) return;

        if (!validateForm()) {
            toast.error('Please fill in all required fields correctly.');
            return;
        }

        const payload: Partial<User> = { ...user };

        if (payload.role !== 'CUSTOMER') {
            delete payload.reliabilityScore;
            delete payload.preferences;
        }

        try {
            await API.updateUser(id, payload);
            toast.success('User profile updated successfully!');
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

    if (loading || !user) {
        return (
            <div className="layout-container text-center mt-5">
                <Spinner animation="border" />
                <p>Loading user...</p>
            </div>
        );
    }

    return (
        <div className="form-container">
            <div className="form-container-title">
                <div className="form-title-left">
                    {!isFirstConfig && (
                        <HiArrowUturnLeft
                            className="back-button"
                            data-testid="back"
                            onClick={() => navigate(-1)}
                        />
                    )}
                    <h2>Edit Profile</h2>
                </div>
                <div className="form-title-actions">
                    <LiaCheckCircle className="save-button-icon" data-testid="save" onClick={() => void handleSave()} />
                </div>
            </div>

            {isFirstConfig && (
                <p className="text-danger">Please complete your profile to proceed.</p>
            )}

            <p className="form-notice">
                A complete and accurate profile is required to access all our services.
            </p>

            <Form noValidate>
                <Row>
                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>First Name</Form.Label>
                            <Form.Control
                                type="text"
                                value={firstName}
                                onChange={(e) => {
                                    setFirstName(e.target.value);
                                    if (errors.firstName) setErrors(p => ({...p, firstName: undefined}));
                                }}
                                placeholder="Enter first name"
                                required
                                isInvalid={!!errors.firstName}
                            />
                            <Form.Control.Feedback type="invalid">
                                {errors.firstName}
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Last Name</Form.Label>
                            <Form.Control
                                type="text"
                                value={lastName}
                                onChange={(e) => {
                                    setLastName(e.target.value);
                                    if (errors.lastName) setErrors(p => ({...p, lastName: undefined}));
                                }}
                                placeholder="Enter last name"
                                required
                                isInvalid={!!errors.lastName}
                            />
                            <Form.Control.Feedback type="invalid">
                                {errors.lastName}
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Email</Form.Label>
                            <Form.Control type="email" value={user.email} readOnly style={{ backgroundColor: '#e9ecef' }} />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Phone Number</Form.Label>
                            <Form.Control
                                type="tel"
                                value={user.phoneNumber}
                                onChange={(e) => handleChange('phoneNumber', e.target.value)}
                                placeholder="Enter phone number"
                                required
                                isInvalid={!!errors.phoneNumber}
                            />
                            <Form.Control.Feedback type="invalid">
                                {errors.phoneNumber}
                            </Form.Control.Feedback>
                        </Form.Group>
                    </Col>

                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>Address</Form.Label>
                            <Form.Control
                                type="text"
                                value={user.address}
                                onChange={(e) => handleChange('address', e.target.value)}
                                placeholder="Enter address"
                                required
                                isInvalid={!!errors.address}
                            />
                            <Form.Control.Feedback type="invalid">
                                {errors.address}
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Date of Birth</Form.Label>
                            <Form.Control
                                type="date"
                                value={user.dateOfBirth}
                                onChange={(e) => handleChange('dateOfBirth', e.target.value)}
                                required
                                isInvalid={!!errors.dateOfBirth}
                                max={new Date().toISOString().split("T")[0]}
                            />
                            <Form.Control.Feedback type="invalid">
                                {errors.dateOfBirth}
                            </Form.Control.Feedback>
                        </Form.Group>

                        {user.role === 'CUSTOMER' && (
                            <Form.Group className="mb-3">
                                <Form.Label>Preferences</Form.Label>
                                <Form.Control
                                    type="text"
                                    value={user.preferences ?? ''}
                                    onChange={(e) => handleChange('preferences', e.target.value)}
                                    placeholder="e.g., email,sms"
                                />
                            </Form.Group>
                        )}
                    </Col>
                </Row>
            </Form>
        </div>
    );
};

export default UserEdit;
