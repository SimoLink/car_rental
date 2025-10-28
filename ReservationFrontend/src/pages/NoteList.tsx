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
    const [showAddNoteModal, setShowAddNoteModal] = useState(false);
    const [showViewNoteModal, setShowViewNoteModal] = useState(false);
    const [currentNote, setCurrentNote] = useState<NoteInt | undefined>(undefined);
    const [newNoteContent, setNewNoteContent] = useState<string>('');
    const [loading, setLoading] = useState(true);
    const [fromFilter, setFromFilter] = useState<string>('');
    const [toFilter, setToFilter] = useState<string>('');
    const [authorFilter, setAuthorFilter] = useState<string>('');
    const [filter, setFilter] = useState({
        from: '',
        to: '',
        author: '',
    });
    const [showSortModal, setShowSortModal] = useState(false);
    const [keySort, setKeySort] = useState<{value: string, label: string}>({value: '', label: ''});
    const [sortOrder, setSortOrder] = useState<{value: string, label: string}>({value: '', label: ''});
    const [sort, setSort] = useState({
        key: '',
        order: '',
    });
    const [showFilterModal, setShowFilterModal] = useState(false);
    const PAGE_SIZE = 10;
    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };

    const openViewNoteModal = (note: NoteInt) => {
        setCurrentNote(note);
        setShowViewNoteModal(true);
    };

    const loadData = async () => {
        setLoading(true);
        try {
            const fromDateTime = filter.from ? `${filter.from}:00` : '';
            const toDateTime = filter.to ? `${filter.to}:59`: '';
            const notesData: NoteInt[] | undefined = await API.getNotes(
                vehicleId as unknown as number,
                currentPage - 1,
                PAGE_SIZE,
                fromDateTime,
                toDateTime,
                filter.author,
                sort.key,
                sort.order
            );
            if (notesData && notesData.length > 0) {
                setNotes(notesData);

                if (notesData.length < PAGE_SIZE) {
                    setTotalPages(currentPage);
                } else {
                    setTotalPages(currentPage + 1);
                }

            } else {
                setNotes([]);
                setTotalPages(currentPage);
            }
        } catch (error) {
            console.error("Error loading data:", error);
            toast.error("Failed to load notes.");
            setNotes([]);
            setTotalPages(currentPage);
        } finally {
            setLoading(false);
        }
    };

    const handleCloseViewNoteModal = () => setShowViewNoteModal(false);

    useEffect(() => {
        void loadData();
    }, [currentPage, filter, sort, vehicleId]);


    const handleCloseAddNoteModal = () => setShowAddNoteModal(false);

    const handleAddNewNote = async () => {
        if (!newNoteContent.trim()) {
            toast.warn("Note content cannot be empty.");
            return;
        }
        try {
            const fullNotePayload: NoteInt = {
                id: 0,
                author: 'admin',
                content: newNoteContent,
                createdAt: new Date().toISOString()
            };

            await API.addNote(vehicleId as unknown as number, fullNotePayload);

            await loadData();
            setNewNoteContent('');
            toast.success("Note added successfully!");
        } catch (error: any) {
            console.error("Error creating note:", error);
            toast.error(`Failed to add note: ${error.message || 'Unknown error'}`);
        } finally {
            setShowAddNoteModal(false);
        }
    };

    const applyFilters = () => {
        if (fromFilter && toFilter && new Date(fromFilter) > new Date(toFilter)) {
            toast.error("'From' date cannot be after 'To' date.");
            return;
        }
        setFilter({
            from: fromFilter,
            to: toFilter,
            author: authorFilter,
        });
        setCurrentPage(1);
        setShowFilterModal(false);
    };

    const clearFilter = () => {
        setFromFilter('');
        setToFilter('');
        setAuthorFilter('');
        setFilter({ from: '', to: '', author: '' });
        setCurrentPage(1);
        setShowFilterModal(false);
    }

    const handleSortOrderChange = (selectedOption: { value: string; label: string } | null) => {
        setSortOrder(selectedOption ? selectedOption : {value: '', label: ''});
    };

    const handleKeySortChange = (selectedOption: { value: string; label: string } | null) => {
        setKeySort(selectedOption ? selectedOption : {value: '', label: ''});
    };

    const applySort = () => {
        setSort({
            key: keySort.value,
            order: sortOrder.value.toUpperCase(),
        });
        setCurrentPage(1);
        setShowSortModal(false);
    }

    const clearSort = () => {
        setShowSortModal(false);
        setKeySort({value: '', label: ''});
        setSortOrder({value: '', label: ''});
        setSort({ key: '', order: '' });
        setCurrentPage(1);
    }

    const formatDate = (dateString: string) => {
        if (!dateString) return 'N/A';
        return new Date(dateString).toLocaleString();
    }

    return (
        <div className="layout-container">
            <div className="layout-container-title">
                <h1>Notes for Vehicle {vehicleId}</h1>
                <Button className='add-button' onClick={()=>setShowAddNoteModal(true)}>
                    Add Note
                </Button>
            </div>

            <div className="controls-container">
                <div style={{ flexGrow: 1 }}></div>
                <div className="filter-buttons">
                    <Button onClick={()=>setShowFilterModal(true)} className='filter-button'>
                        Filters
                    </Button>
                    <Button className='filter-button' onClick={()=>setShowSortModal(true)}>
                        Sort
                    </Button>
                </div>
            </div>

            <div className="table-wrapper">
                <Table hover className="reservation-table">
                    <thead>
                    <tr>
                        <th>Note ID</th>
                        <th>Created At</th>
                        <th>Author</th>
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
                            onClick={() => openViewNoteModal(note)}
                            style={{ cursor: 'pointer' }}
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

            <Modal show={showAddNoteModal} onHide={handleCloseAddNoteModal}>
                <Modal.Header closeButton>
                    <Modal.Title>New Note</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Label>Note Content</Form.Label>
                            <Form.Control
                                as="textarea"
                                value={newNoteContent}
                                onChange={(event) => setNewNoteContent(event.target.value)}
                                rows={5}
                                placeholder="Write your note here..."
                            />
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={handleCloseAddNoteModal}>
                        Cancel
                    </Button>
                    <Button variant="primary" onClick={handleAddNewNote}>
                        Save Note
                    </Button>
                </Modal.Footer>
            </Modal>

            <Modal show={showViewNoteModal} onHide={handleCloseViewNoteModal}>
                <Modal.Header closeButton>
                    <Modal.Title>Note Details (ID: {currentNote?.id})</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <p><strong>Author:</strong> {currentNote?.author}</p>
                    <p><strong>Created At:</strong> {currentNote ? formatDate(currentNote.createdAt) : 'N/A'}</p>
                    <hr/>
                    <p><strong>Content:</strong></p>
                    <div style={{ whiteSpace: 'pre-wrap', maxHeight: '300px', overflowY: 'auto', background: '#f8f9fa', padding: '1rem', borderRadius: '0.5rem' }}>
                        {currentNote?.content}
                    </div>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={handleCloseViewNoteModal}>
                        Close
                    </Button>
                </Modal.Footer>
            </Modal>

            <Modal show={showFilterModal} onHide={() => setShowFilterModal(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Filters</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Label>Author</Form.Label>
                            <Form.Control type="text" value={authorFilter} onChange={(event) => setAuthorFilter(event.target.value)} placeholder="Enter author name"/>
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>From Date/Time</Form.Label>
                            <Form.Control type="datetime-local" value={fromFilter} onChange={(event) => setFromFilter(event.target.value)}/>
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>To Date/Time</Form.Label>
                            <Form.Control type="datetime-local" value={toFilter} onChange={(event) => setToFilter(event.target.value)}/>
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={clearFilter}>
                        Clear
                    </Button>
                    <Button variant="primary" onClick={applyFilters}>
                        Apply
                    </Button>
                </Modal.Footer>
            </Modal>

            <Modal show={showSortModal} onHide={() => setShowSortModal(false)}>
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
                                ]}
                                value={keySort.value ? keySort : null}
                                onChange={handleKeySortChange}
                                placeholder="Select field..."
                                isClearable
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
                                value={sortOrder.value ? sortOrder : null}
                                onChange={handleSortOrderChange}
                                placeholder="Select order..."
                                isClearable
                            />
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={clearSort}>
                        Clear
                    </Button>
                    <Button variant="primary" onClick={applySort}>
                        Apply
                    </Button>
                </Modal.Footer>
            </Modal>

        </div>
    );
};

export default NoteList;

