package com.sepmist.app.domain.model

enum class QuotationStatus(val label: String) {
    DRAFT("Draft"),
    FINALIZED("Finalized"),
    SENT("Sent to Client"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled")
}

enum class ImageRole {
    PRIMARY,
    GALLERY,
    SPECIFICATION,
    THUMBNAIL
}

enum class MaterialGroup(val label: String) {
    METALLIC("SS / Metallic"),
    NON_METALLIC("PP / Non-Metallic"),
    CERAMIC("Ceramic"),
    SPECIAL_ALLOY("Special Alloy / Exotic")
}

enum class UserRole {
    EMPLOYEE,
    ADMINISTRATOR
}
