import '../style/pagination.css'

function Pagination(props: { currentPage: number; totalPages: number; handlePageChange: (page: number) => void }) {
    return (
        <div className="pagination-container">
            {props.currentPage !== 1 && (
                <button
                    className="pagination-nav"
                    disabled={props.currentPage === 1}
                    onClick={() => props.handlePageChange(props.currentPage - 1)}
                >
                    &lt; Back
                </button>
            )}
            {Array.from({ length: props.totalPages }, (_, index) => (
                <button
                    key={index}
                    className={`pagination-button ${props.currentPage === index + 1 ? 'active' : ''}`}
                    onClick={() => props.handlePageChange(index + 1)}
                >
                    {index + 1}
                </button>
            ))}
            {props.totalPages > 1 && props.currentPage !== props.totalPages && (
                <button
                    className="pagination-nav"
                    disabled={props.currentPage === props.totalPages}
                    onClick={() => props.handlePageChange(props.currentPage + 1)}
                >
                    Next &gt;
                </button>
            )}
        </div>
    );
}

export default Pagination;
