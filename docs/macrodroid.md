# MacroDroid automation

Hail includes a native MacroDroid action plugin with
multi-app selection.

## Features

- Freeze selected applications.
- Automatically add successfully frozen apps to Hail Home.
- Unfreeze applications without removing them from Home.
- Toggle the frozen state of selected applications.
- Search and filter installed applications.
- Select multiple applications in one action.
- Material 3 interface with light and dark theme support.

## Usage

1. Configure a supported working mode in Hail.
2. Create or edit a macro in MacroDroid.
3. Add a Locale/Tasker plugin action.
4. Select Hail Automation.
5. Choose Freeze, Unfreeze, or Toggle.
6. Select the applications and save the configuration.

The configured action runs when the macro is triggered.

## Authorization

Each saved configuration receives an authorization token
associated with its action and selected packages.

Incoming requests are validated before execution.
Authorization records are stored in Hail's private storage.

To invalidate saved configurations, open Hail Settings,
find Automation, and select Revoke all automation permissions.

Previously saved actions must then be configured again.

## Limitations

- Force Stop modes support Freeze only.
- Tasker compatibility has not been verified.
- Revocation does not interrupt an already running batch.
- Editing a configuration does not revoke older authorizations.
- Concurrent automation batches are serialized, but strict
  execution order is not guaranteed.
- Freezing essential system applications can cause device
  instability. System apps should be selected carefully.

## Testing

The plugin was built against upstream Hail and tested with
MacroDroid 6.3.6 on Android 16 using Root Disable mode.

Four two-app execution batches completed successfully,
with eight successful app operations and no reported failures.
