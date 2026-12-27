# Getting started with meta-joshua

## Prerequisites

- Docker 20.10+, GNU Make 4.0+ and curl.
- `bmaptool` for flashing.

## Build

```bash
make image     # full Yocto image
make sdk
```

`make build` only prints a notice; it builds nothing.

## Run

```bash
make flash DEVICE=/dev/sdX   # erases the target device
```

## Test

Not applicable: no test target exists.

## Troubleshooting

- Show targets: `make help`.
- If the kas image is missing: `make kas-image`.
