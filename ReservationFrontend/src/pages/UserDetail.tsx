import React, { useEffect, useState } from 'react';
import { Col, Row, Spinner } from 'react-bootstrap';
import { useNavigate, useParams } from 'react-router-dom';
import { User } from '../utils/interfaces.ts';
import { toast } from 'react-toastify';
import { HiArrowUturnLeft } from 'react-icons/hi2';
import { PiNotePencilThin, PiTrashThin } from 'react-icons/pi';
import '../style/form.css';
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
            <div className="text-center mt-5">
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
            <div className="container mt-4">
                <h2 className="text-danger p-4 text-center">Access Denied</h2>
                <p className="text-center">You only have permission to view your own profile.</p>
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
            <div className="text-center mt-5">
                <Spinner animation="border" />
                <p>Loading user details...</p>
            </div>
        );
    }

    if (!user) {
        return (
            <div className="text-center mt-5">
                <p>User not found.</p>
            </div>
        );
    }

    return (
        <div className="form-container">
            <h2 className="form-container-title">
                <HiArrowUturnLeft className="back-button" onClick={() => navigate(-1)} />
                User #{user.id}
                <div className="icon-buttons">
                    <PiNotePencilThin className="edit-button" onClick={() => navigate(`/ui/users/${user.id}/edit`)} />
                    <PiTrashThin className="delete-button" onClick={handleDelete} />
                </div>
            </h2>

            <Row className="mb-3">
                <Col md={4}><strong>Name:</strong></Col>
                <Col md={8}>{user.name}</Col>
            </Row>
            <Row className="mb-3">
                <Col md={4}><strong>Email:</strong></Col>
                <Col md={8}>{user.email}</Col>
            </Row>
            <Row className="mb-3">
                <Col md={4}><strong>Phone Number:</strong></Col>
                <Col md={8}>{user.phoneNumber}</Col>
            </Row>
            <Row className="mb-3">
                <Col md={4}><strong>Address:</strong></Col>
                <Col md={8}>{user.address}</Col>
            </Row>
            <Row className="mb-3">
                <Col md={4}><strong>Date of Birth:</strong></Col>
                <Col md={8}>{user.dateOfBirth}</Col>
            </Row>
            <Row className="mb-3">
                <Col md={4}><strong>Role:</strong></Col>
                <Col md={8}>{user.role}</Col>
            </Row>

            {user.role === 'CUSTOMER' && (
                <>
                    <Row className="mb-3">
                        <Col md={4}><strong>Reliability Score:</strong></Col>
                        <Col md={8}>{user.reliabilityScore ?? 'N/A'}</Col>
                    </Row>
                    <Row className="mb-3">
                        <Col md={4}><strong>Preferences:</strong></Col>
                        <Col md={8}>{user.preferences ?? 'N/A'}</Col>
                    </Row>
                </>
            )}
        </div>
    );
};

export default UserDetail;