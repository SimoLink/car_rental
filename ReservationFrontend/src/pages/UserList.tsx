import React, { useEffect, useState } from 'react';
import { Form, Table } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { User } from '../utils/interfaces.ts';
import API from '../service/API.ts';
import { toast } from 'react-toastify';
import { useUser } from "./UserContext.tsx";
import '../style/list.css';
import '../style/form.css';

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
            <div className="layout-container">
                <h1>Users</h1>
                <p>Verifying permissions...</p>
            </div>
        );
    }

    return (
        <div className="layout-container">
            <div className="layout-container-title">
                <h1>Users</h1>
                {/*isManager && (
                    <Button className="add-button" onClick={() => navigate('new')}>
                        Add User
                    </Button>
                )*/}
            </div>

            <div className="controls-container">
                <div style={{ flexGrow: 1 }}></div>
                <div className="filter-buttons">
                    <Form.Select
                        className="form-select"
                        value={roleFilter}
                        onChange={(e) => setRoleFilter(e.target.value)}
                        style={{ width: '200px', margin: 0 }}
                    >
                        <option value="ALL">All Roles</option>
                        <option value="CUSTOMER">Customer</option>
                        <option value="STAFF">Staff</option>
                        <option value="FLEET_MANAGER">Fleet Manager</option>
                        <option value="MANAGER">Manager</option>
                    </Form.Select>
                </div>
            </div>

            <div className="table-wrapper">
                <Table hover className="reservation-table">
                    <thead>
                    <tr>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Phone Number</th>
                        <th>Address</th>
                        <th>Reliability Score</th>
                    </tr>
                    </thead>
                    <tbody>
                    {loading && (
                        <tr>
                            <td colSpan={6} className="text-center">
                                Loading users...
                            </td>
                        </tr>
                    )}
                    {!loading && users.length === 0 && (
                        <tr>
                            <td colSpan={5} className="text-center document-list-empty">
                                No users found.
                            </td>
                        </tr>
                    )}
                    {!loading && users.map((user) => (
                        <tr
                            key={user.id}
                            onClick={() => navigate(`${user.id}`)}
                        >
                            <td>{user.name}</td>
                            <td>{user.email}</td>
                            <td>
                                <span className={`status-badge status-role-${user.role?.toLowerCase()}`}>
                                        {user.role}
                                    </span>
                            </td>
                            <td>{user.phoneNumber || 'N/A'}</td>
                            <td>{user.address || 'N/A'}</td>
                            <td>{user.reliabilityScore ?? 'N/A'}</td>
                        </tr>
                    ))}
                    </tbody>
                </Table>
            </div>
        </div>
    );
};

export default UserList;