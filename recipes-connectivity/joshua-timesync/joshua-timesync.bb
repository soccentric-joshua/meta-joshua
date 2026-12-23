SUMMARY = "Joshua time synchronisation — enable systemd-timesyncd"
LICENSE = "AGPL-3.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/AGPL-3.0-only;md5=73f1eb20517c55bf9493b7dd6e480788"

SRC_URI = " \
    file://85-joshua-timesync.preset \
"

inherit allarch

do_install() {
    install -d ${D}${systemd_unitdir}/system-preset
    install -m 0644 ${WORKDIR}/85-joshua-timesync.preset \
                    ${D}${systemd_unitdir}/system-preset/85-joshua-timesync.preset
}

FILES:${PN} = "${systemd_unitdir}/system-preset/85-joshua-timesync.preset"
