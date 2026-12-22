
private fun requestRole() {
    val manager = getSystemService(
        Context.ROLE_SERVICE
    ) as RoleManager

    if (!manager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
        status.text = "Call screening is unavailable."
        return
    }

    if (manager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
        status.text = "Screening: Enabled"
        return
    }

    startActivityForResult(
        manager.createRequestRoleIntent(
            RoleManager.ROLE_CALL_SCREENING
        ),
        100
    )
}
