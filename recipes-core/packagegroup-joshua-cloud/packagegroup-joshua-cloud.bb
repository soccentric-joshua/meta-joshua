SUMMARY = "Joshua cloud/telemetry package group"
DESCRIPTION = "Meta-package for cloud connectivity and telemetry tooling — \
MQTT client/broker (mosquitto), NTP-based time synchronisation (chrony), \
and HTTP transport (curl). Not installed by default (see joshua-image.bb); \
add packagegroup-joshua-cloud to IMAGE_INSTALL for deployments that need \
cloud/telemetry connectivity."
HOMEPAGE = "https://github.com/soccentric-joshua/Joshua-OS"
LICENSE = "AGPL-3.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/AGPL-3.0-only;md5=73f1eb20517c55bf9493b7dd6e480788"

inherit packagegroup

PACKAGES = "${PN}"
ALLOW_EMPTY:${PN} = "1"

RDEPENDS:${PN} = " \
    mosquitto \
    mosquitto-clients \
    chrony \
    curl \
"
