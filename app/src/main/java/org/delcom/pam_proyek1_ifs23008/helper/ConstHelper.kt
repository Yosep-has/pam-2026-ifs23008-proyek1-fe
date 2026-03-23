package org.delcom.pam_proyek1_ifs23008.helper

class ConstHelper {
    // Route Names
    enum class RouteNames(val path: String) {
        AuthLogin(path = "auth/login"),
        AuthRegister(path = "auth/register"),

        Home(path = "home"),

        Profile(path = "profile"),
        Farms(path = "farms"),
        FarmsAdd(path = "farms/add"),
        FarmsDetail(path = "farms/{farmId}"),
        FarmsEdit(path = "farms/{farmId}/edit"),
    }
}
