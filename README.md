# meta-joshua

Yocto layer for Joshua on TI AM62A.

Joshua-OS adds this layer to its build to create flashable Linux images and update packages. The layer holds the image recipes, board changes, system services and update scripts. Most users should build through [Joshua-OS](https://github.com/soccentric-joshua/Joshua-OS) and come here to change what goes into an image.

## Features

- Production, validation and 20 market-specific images
- Network setup with systemd-networkd and Wi-Fi
- SWUpdate configuration and scripts for A/B system slots
- First-boot setup of `/home` and user directories
- Boot log capture and disk usage checks
- Rust 1.88.0 recipes for components that need a newer compiler

## Status

Known gaps:

- **Updates do not work yet.** `make swu` leaves the kernel and device tree names in `sw-description` unfilled, and the board configuration does not select the A/B disk layout.
- **A new slot can never be confirmed.** `swupdate-bootcheck.sh` waits for `joshua-services.service`, which no recipe installs.
- **The local build needs a fix.** `kas/repos/meta-joshua.yaml` asks for the branch `scarthgap`, but this repository only has `master`. Build from Joshua-OS instead.
- **No results recorded.** No build, boot or update result for this layer on real hardware is recorded here. Treat images as development builds.
- **Builds are not reproducible.** The Joshua-HAL, Joshua-Client and WebConfig recipes follow the latest commit of their branch, so two builds can use different sources.
- **The extra kernel settings are not used.** `recipes-kernel/linux/files/joshua-base.cfg` is present, but no recipe applies it.

## Requirements

| Item | Value |
|---|---|
| Yocto series | `scarthgap` |
| Layers needed | `core`, `meta-ti-bsp`, `openembedded-layer`, `networking-layer`, `swupdate` |
| Yocto machine | `am62axx-evm` |
| Layer priority | 10 |

The names are the ones in `conf/layer.conf`. Joshua-OS fetches all of these layers for you.

## Quick start

You need a Linux host with Docker, GNU Make, Git and curl. A Yocto build can take 100 GB of disk space or more and some hours.

```bash
git clone https://github.com/soccentric-joshua/Joshua-OS.git
cd Joshua-OS
make setup
make build joshua-am62a
```

Find your card or disk with `lsblk`, then write the image to it. **This erases the device.**

```bash
make flash joshua-am62a DEVICE=/dev/sdX
```

To work on the layer itself, clone it:

```bash
git clone https://github.com/soccentric-joshua/meta-joshua.git
```

Joshua-OS checks the layer out to `meta/meta-joshua`, as set in its `kas/repos/meta-joshua.yaml`. That file pins a commit: to build your own changes, change the commit there.

## Images

| Image | Use |
|---|---|
| `joshua-image` | Base system with Joshua-HAL and Joshua-Client; the other images build on it |
| `joshua-image-production` | For products: Joshua-HAL and WebConfig, without Joshua-Client |
| `joshua-image-ivv` | Production plus Joshua-Client, for verification and validation |

There are 20 more images for specific markets, such as `joshua-image-robotics` and `joshua-image-medical`. They are all in `recipes-core/images/`. They keep the validation client by default, and add compilers and debugging tools, so do not use them as they are for products.

Joshua-OS builds the production and validation images by default.

### Logging in

The `joshua` account is locked and has no password. Add an SSH key to log in.

### Disk layout

- `wic/sdimage-am62x.wks`: A/B layout, shown below; not selected by any board file
- `wic/sdimage-joshua.wks`: layout with a 256 MiB `boot`; not selected either

| Label | Size | Purpose |
|---|---|---|
| `boot` | 512 MiB | Kernel, device tree and boot files |
| `rootfs-a` | 8 GiB | System slot A |
| `rootfs-b` | 8 GiB | System slot B |
| `home` | 512 MiB | User data, kept by updates |

Images use the default layout from meta-ti until a board file sets `WKS_FILE`.

## Updates

1. `pre-install.sh` finds the inactive slot and backs up the kernel and device tree.
2. SWUpdate writes the new system to that slot.
3. `post-install.sh` points `extlinux.conf` at the new slot and allows three boot tries.
4. After the reboot, `swupdate-bootcheck` should confirm the slot; see Status.

This is the intended flow. It needs the A/B layout, so it cannot work with the current images.

`scripts/generate-swu-keys.sh` creates signing keys. Never commit the private key.

## Configuration

Set these in the kas configuration or `local.conf`:

| Variable | Default | Purpose |
|---|---|---|
| `JOSHUA_DEV_BUILD` | off | `1` takes the latest Instrumentation commit |

WebConfig listens on port 8443 and, without encryption, on port 80. Change this in `recipes-apps/webconfig/files/webconfigd.env`.

Wi-Fi is not configured by default. Add your network in `recipes-connectivity/joshua-connectivity/files/wpa_supplicant-wlan0.conf`.

## Commands

These run in this repository:

| Command | Purpose |
|---|---|
| `make help` | List the targets |
| `make image joshua-am62a` | Build `joshua-image` in Docker |
| `make sdk joshua-am62a` | Build the SDK installer |
| `make esdk joshua-am62a` | Build the extensible SDK installer |
| `make shell joshua-am62a` | Open a shell in the build container |
| `make flash joshua-am62a DEVICE=/dev/sdX` | Write the image; erases the device |
| `make clean` | Delete `build/` |
| `make clean-all` | Also delete downloads and the build cache |
| `make ci` | Run `bootstrap.sh`, which runs the stages in `.basecamp.yml` |

`make build`, `make setup`, `make test` and `make lint` only print a message.

The local build is a second way to build, separate from Joshua-OS. It makes `joshua-image`, not the production or validation image.

## Testing

This layer has no automated tests. Build an image in Joshua-OS, then check boot, login, network, update and rollback on your board.

## Repository layout

| Path | Contents |
|---|---|
| `conf/` | Layer configuration |
| `kas/` | Board and source configuration for the local build |
| `docker/` | Build container and SDK image files |
| `recipes-apps/` | WebConfig and application recipes |
| `recipes-bsp/` | Board support, HAL and client recipes |
| `recipes-connectivity/` | Network setup |
| `recipes-core/` | Images, package groups and system services |
| `recipes-devtools/` | Build tool recipes |
| `recipes-kernel/` | Kernel settings and patches |
| `recipes-support/` | Support libraries and SWUpdate build settings |
| `recipes-swupdate/` | Update configuration and boot checks for the device |
| `scripts/` | Helper scripts |
| `swupdate/` | Update package description and install scripts |
| `wic/` | Disk layouts |
| `docs/` | Overview, getting started, system diagram |

## How it fits

![How meta-joshua fits in](docs/diagrams/system.drawio.svg)

It builds Joshua-Client, Joshua-HAL, Joshua-Configuration and Joshua-Instrumentation from their Git repositories. Joshua-OS includes this layer.

## Documentation

- [Overview](docs/overview.md)
- [Getting started](docs/getting-started.md)
- [Changelog](CHANGELOG.md)

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Report security problems as described in [SECURITY.md](SECURITY.md).

## License

Dual licensed: AGPL-3.0-only ([LICENSE](LICENSE)) or a [proprietary license](LICENSE-PROPRIETARY.md). Third-party code keeps its own license.
