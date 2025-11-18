import React, { useEffect, useState } from 'react';
import { Col, Row, Spinner, Form } from 'react-bootstrap';
import { useNavigate, useParams } from 'react-router-dom';
import { User } from '../utils/interfaces.ts';
import { toast } from 'react-toastify';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import { PiNotePencilThin, PiTrashThin } from 'react-icons/pi';
import '../style/form.css';
import '../style/list.css';
import API from '../service/API.ts';
import { useUser } from './UserContext.tsx';

const UserDetail: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();
    const [user, setUser] = useState<User | null>(null);
    const [loading, setLoading] = useState(true);

    const { dbUser, isLoading: isAuthLoading } = useUser();

    if (isAuthLoading) {
        return (
            <div className="layout-container text-center mt-5">
                <Spinner animation="border" />
                <p>Verifying permissions...</p>
            </div>
        );
    }

    const isCustomerViewingOthersProfile =
        dbUser &&
        dbUser.role === 'CUSTOMER' &&
        typeof dbUser.id !== 'undefined' &&
        dbUser.id.toString() !== id;

    if (isCustomerViewingOthersProfile) {
        return (
            <div className="layout-container text-center mt-4">
                <h2 className="text-danger p-4">Access Denied</h2>
                <p>You only have permission to view your own profile.</p>
            </div>
        );
    }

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
            } finally {
                setLoading(false);
            }
        };

        void fetchUser();
    }, [id]);

    const handleDelete = async () => {
        if (!user) return;
        if (!window.confirm("Are you sure you want to delete this user?")) return;
        try {
            await API.deleteUser(user.id!);
            toast.success("User deleted successfully.");
            navigate('/ui/users');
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

    if (loading) {
        return (
            <div className="layout-container text-center mt-5">
                <Spinner animation="border" />
                <p>Loading user details...</p>
            </div>
        );
    }

    if (!user) {
        return (
            <div className="layout-container text-center mt-5">
                <p>User not found.</p>
            </div>
        );
    }

    return (
        <div className="form-container">
            <div className="form-container-title">
                <div className="form-title-left">
                    <HiArrowUturnLeft className="back-button" onClick={() => navigate(`/ui`)} />
                    <h2>{user.name}</h2>
                </div>
                <div className="form-title-actions">
                    <PiNotePencilThin className="edit-button" onClick={() => navigate(`/ui/users/${user.id}/edit`)} />
                    <PiTrashThin className="delete-button-icon" onClick={handleDelete} />
                </div>
            </div>

            <Form>
                <Row>
                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>Name</Form.Label>
                            <Form.Control readOnly value={user.name} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Email</Form.Label>
                            <Form.Control readOnly value={user.email} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Phone Number</Form.Label>
                            <Form.Control readOnly value={user.phoneNumber} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Address</Form.Label>
                            <Form.Control readOnly value={user.address} />
                        </Form.Group>
                    </Col>
                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>Date of Birth</Form.Label>
                            <Form.Control readOnly value={user.dateOfBirth} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Role</Form.Label>
                            <Form.Control readOnly value={user.role} />
                        </Form.Group>

                        {user.role === 'CUSTOMER' && (
                            <>
                                <Form.Group className="mb-3">
                                    <Form.Label>Reliability Score</Form.Label>
                                    <Form.Control readOnly value={user.reliabilityScore ?? 'N/A'} />
                                </Form.Group>
                                <Form.Group className="mb-3">
                                    <Form.Label>Preferences</Form.Label>
                                    <Form.Control readOnly value={user.preferences ?? 'N/A'} />
                                </Form.Group>
                            </>
                        )}
                    </Col>
                </Row>
            </Form>
        </div>
    );
};

export default UserDetail;