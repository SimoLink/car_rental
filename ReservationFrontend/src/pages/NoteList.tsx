import React, { useState, useEffect } from 'react';
import {Button, Modal, Form, Table} from 'react-bootstrap';
import { useParams, useNavigate } from 'react-router-dom';
import '../style/list.css';
import '../style/form.css';
import Pagination from "../components/Pagination.tsx";
import {NoteInt} from "../utils/interfaces";
import API from "../service/API.ts";
import Select from "react-select";
import { toast } from "react-toastify";

const NoteList: React.FC = () => {
    const [notes, setNotes] = useState<NoteInt[]>([]);
    useNavigate();
    const {vehicleId} = useParams();
    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [show, setShow] = useState(false);
    const [showNote, setShowNote] = useState(false);
    const [textNote, setTextNote] = useState<NoteInt | undefined>(undefined);
    const [newNote, setNewNote] = useState<string>('');
    const [loading, setLoading] = useState(true);
    const [from,setFrom] = useState<string>('');
    const [to,setTo] = useState<string>('');
    const [author,setAuthor] = useState<string>('');
    const [filter, setFilter] = useState({
        from: '',
        to: '',
        author: '',
    });
    const [showSort, setShowSort] = useState(false);
    const [keySort, setKeySort] = useState({value: '', label: ''});
    const [sortOrder, setSortOrder] = useState({value: '', label: ''});
    const [sort, setSort] = useState({
        key: '',
        order: '',
    });
    const [showFilter, setShowFilter] = useState(false);

    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };

    const openTextNote = (note: NoteInt) => {
        setTextNote(note);
        setShowNote(true);
    };

    const loadData = async () => {
        setLoading(true);
        try {
            setTotalPages(2);
            const notes: NoteInt[] | undefined = await API.getNotes(
                vehicleId as unknown as number,
                currentPage - 1,
                10,
                filter.from,
                filter.to,
                filter.author,
                sort.key,
                sort.order
            );
            if (notes) {
                setNotes(notes);
            }
        } catch (error) {
            console.error("Error loading data:", error);
        } finally {
            setLoading(false);
        }
    };

    const handleCloseShowNote = () => setShowNote(false);
    useEffect(() => {
        void loadData();
    }, [currentPage, filter, sort, vehicleId]);


    const handleClose = () => setShow(false);
    const handleSubmit = async () => {
        try {
            await API.addNote(vehicleId as unknown as number, {
                id: notes.length + 1,
                author: 'admin',
                content: newNote,
                createdAt: new Date().toISOString()
            });
            await loadData();
            setNewNote('');
        } catch (error) {
            console.error("Error creating note:", error);
        } finally {
            setShow(false);
        }
    };


    const applyFilters = () => {
        if (from && to && new Date(from) > new Date(to)) {
            toast.error("'From' date cannot be after 'To' date.");
            return;
        }

        const newFilter = {
            from: from,
            to: to,
            author: author,
        };

        setFilter(newFilter);
        setShowFilter(false);
    };

    const clearFilter = () => {
        setFrom('');
        setTo('');
        setAuthor('')
        setShowFilter(false);
        setFilter({
            from: '',
            to: '',
            author: '',
        })
    }

    const handleSortOrderChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setSortOrder(selectedOption);
        }
    };

    const handleKeySortChange = (selectedOption: { value: string; label: string } | null) => {
        if (selectedOption) {
            setKeySort(selectedOption);
        }
    };


    const applySort = () => {
        setSort({
            key: keySort.value,
            order: sortOrder.value.toUpperCase(),
        });
        setShowSort(false);
    }

    const clearSort = () => {
        setShowSort(false);
        setKeySort({value: '', label: ''});
        setSortOrder({value: '', label: ''});
        setSort({
            key: '',
            order: '',
        });
    }

    const formatDate = (dateString: string) => {
        if (!dateString) return 'N/A';
        return new Date(dateString).toLocaleString();
    }

    return (
        <div className="layout-container">
            <div className="layout-container-title">
                <h1>Notes about vehicle {vehicleId}</h1>
                <Button className='add-button' onClick={()=>setShow(true)}>
                    Add Notes
                </Button>
            </div>

            <div className="controls-container">
                <div style={{ flexGrow: 1 }}></div>
                <div className="filter-buttons">
                    <Button onClick={()=>setShowFilter(true)} className='filter-button'>
                        Filters
                    </Button>
                    <Button className='filter-button' onClick={()=>setShowSort(true)}>
                        Sort
                    </Button>
                </div>
            </div>

            <div className="table-wrapper">
                <Table hover className="reservation-table">
                    <thead>
                    <tr>
                        <th>Notes ID</th>
                        <th>Created at</th>
                        <th>Created by</th>
                        <th>Content (Preview)</th>
                    </tr>
                    </thead>
                    <tbody>
                    {loading && (
                        <tr>
                            <td colSpan={4} className="text-center">
                                Loading notes...
                            </td>
                        </tr>
                    )}
                    {!loading && notes.length === 0 && (
                        <tr>
                            <td colSpan={4} className="text-center document-list-empty">
                                No notes available.
                            </td>
                        </tr>
                    )}
                    {!loading && notes.map((note) => (
                        <tr
                            key={note.id}
                            onClick={() => openTextNote(note)}
                        >
                            <td>{note.id}</td>
                            <td>{formatDate(note.createdAt)}</td>
                            <td>{note.author}</td>
                            <td>
                                {note.content.substring(0, 70)}
                                {note.content.length > 70 ? '...' : ''}
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </Table>
            </div>

            <Pagination currentPage={currentPage} handlePageChange={handlePageChange} totalPages={totalPages}/>

            <Modal show={show} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title>New Note</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Control
                                as="textarea"
                                value={newNote}
                                onChange={(event) => setNewNote(event.target.value)}
                                style={{ height: '150px' }}
                                placeholder="Write your note here..."
                            />
                        </Form.Group>

                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="success" onClick={handleSubmit}>
                        Save Changes
                    </Button>
                </Modal.Footer>
            </Modal>

            <Modal show={showNote} onHide={handleCloseShowNote}>
                <Modal.Header closeButton>
                    <Modal.Title>Note {textNote?.id}</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Control
                                as="textarea"
                                value={textNote?.content}
                                readOnly
                                style={{ height: '150px', resize: 'none' }}
                            />
                        </Form.Group>
                    </Form>
                </Modal.Body>
            </Modal>

            <Modal show={showFilter} onHide={() => setShowFilter(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Filters</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Label>Author</Form.Label>
                            <Form.Control type="text" value={author} onChange={(event) => setAuthor(event.target.value)}/>
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>From</Form.Label>
                            <Form.Control type="datetime-local" value={from} onChange={(event) => setFrom(event.target.value)}/>
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>To</Form.Label>
                            <Form.Control type="datetime-local" value={to} onChange={(event) => setTo(event.target.value)}/>
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="info" onClick={clearFilter}>
                        Clear
                    </Button>
                    <Button onClick={applyFilters} variant="outline-warning">
                        Apply
                    </Button>
                </Modal.Footer>
            </Modal>

            <Modal show={showSort} onHide={() => setShowSort(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Sort</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Label>Sort By</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                options={[
                                    { value: 'createdAt', label: 'Created At' },
                                    { value: 'author', label: 'Author' },
                                    { value: 'content', label: 'Content' },
                                ]}
                                value={keySort}
                                onChange={handleKeySortChange}
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Order</Form.Label>
                            <Select
                                classNamePrefix="custom-select"
                                options={[
                                    { value: 'asc', label: 'Ascending' },
                                    { value: 'desc', label: 'Descending' },
                                ]}
                                value={sortOrder}
                                onChange={handleSortOrderChange}
                            />
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="info" onClick={clearSort}>
                        Clear
                    </Button>
                    <Button variant="outline-warning" onClick={applySort}>
                        Apply
                    </Button>
                </Modal.Footer>
            </Modal>

        </div>
    );
};

export default NoteList;