
function getStatusBadge(status) {
    if (status === "APPROVED") {
        return "badge-success";
    } else if (status === "PENDING") {
        return "badge-warning";
    } else if (status === "REJECTED") {
        return "badge-danger";
    } else if (status === "CANCELLED") {
        return "badge-neutral";     
    }
    return "badge-neutral";
}
