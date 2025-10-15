import React, { useEffect, useState } from 'react';
import { ListGroup, Row, Col, Form } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { User } from '../utils/interfaces.ts';
import API from '../service/API.ts';
import { toast } from 'react-toastify';
import { useUser } from "./UserContext.tsx";

const UserList: React.FC = () => {
    const navigate = useNavigate();
    const [users, setUsers] = useState<User[]>([]);
    const [loading, setLoading] = useState(true);
    const [roleFilter, setRoleFilter] = useState<string>('ALL');

    const { isLoading: isUserLoading } = useUser();
    //const { dbUser, isLoading: isUserLoading } = useUser();

    //const userRole = dbUser?.role;
    //const isManager = userRole === "MANAGER";

    useEffect(() => {
        const fetchUsers = async () => {
            setLoading(true);
            try {
                let data: User[];
                switch (roleFilter) {
                    case 'CUSTOMER':
                        data = await API.getAllCustomers();
                        break;
                    case 'STAFF':
                        data = await API.getAllStaff();
                        break;
                    case 'FLEET_MANAGER':
                        data = await API.getAllFleetManagers();
                        break;
                    default:
                        data = await API.getAllUsers();
                }
                setUsers(data);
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
        void fetchUsers();
    }, [roleFilter]);

    if (isUserLoading) {
        return (
            <div>
                <h1>Users</h1>
                <p>Verifying permissions...</p>
            </div>
        );
    }

    return (
        <div>
            <div className="d-flex justify-content-between align-items-center">
                <h1>Users</h1>
                {/*isManager && (
                    <Button className="add-button" onClick={() => navigate('new')}>
                        Add User
                    </Button>
                )*/}

            </div>

            <div className="filter-container my-3">
                <Form.Select
                    value={roleFilter}
                    onChange={(e) => setRoleFilter(e.target.value)}
                    style={{ width: '200px' }}
                >
                    <option value="ALL">All Roles</option>
                    <option value="CUSTOMER">Customer</option>
                    <option value="STAFF">Staff</option>
                    <option value="FLEET_MANAGER">Fleet Manager</option>
                </Form.Select>
            </div>

            <div className="document-list">
                <ListGroup className="document-list-item">
                    <ListGroup.Item className="document-list-item-header">
                        <Row>
                            <Col md={3}>Name</Col>
                            <Col md={3}>Email</Col>
                            <Col md={3}>Role</Col>
                        </Row>
                    </ListGroup.Item>

                    {users.length > 0 && users.map((user) => (
                        <ListGroup.Item
                            key={user.id}
                            onClick={() => navigate(`${user.id}`)}
                        >
                            <Row>
                                <Col md={3}>{user.name}</Col>
                                <Col md={3}>{user.email}</Col>
                                <Col md={3}>{user.role}</Col>
                            </Row>
                        </ListGroup.Item>
                    ))}

                    <ListGroup.Item className="document-list-empty" hidden={!loading && users.length > 0}>
                        <Row>
                            <Col className="text-center" md={12}>
                                {loading ? "Loading users..." : "No users found."}
                            </Col>
                        </Row>
                    </ListGroup.Item>
                </ListGroup>
            </div>
        </div>
    );
};

export default UserList;
