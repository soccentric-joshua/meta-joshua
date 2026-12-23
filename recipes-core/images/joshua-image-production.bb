SUMMARY = "Joshua OS production image"
DESCRIPTION = "Joshua platform base with HAL, WebConfig and Instrumentation (where the board supports it). No validation client."
LICENSE = "AGPL-3.0-only"

JOSHUA_VALIDATION_PACKAGES = ""

require recipes-core/images/joshua-image.bb

IMAGE_INSTALL:append = " \
    joshua-hal \
    webconfigd webconfig-static webconfig-schemas webconfig-manifest \
    instrumentation \
"
