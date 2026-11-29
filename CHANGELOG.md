<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# Analytics Viewer For Firebase Changelog

## [0.6.0]

### Added
- Added a configuration window to select which ADB device should be tracked when multiple devices are connected.
- Added automatic device selection when exactly one ADB device is available.
- Added a `-none-` option to explicitly disable analytics tracking.
- Added device names based on the manufacturer and model reported by the device.

### Changed
- The status indicator now distinguishes between a connected device, no selected device, unavailable ADB, and an unchecked state.
- The status indicator shows the number of available devices when no device is selected.
- Switching devices or selecting `-none-` clears the current events, properties, and filters.
- ADB commands and logcat reading now target the selected device.
- Improved logcat session handling to prevent stale events from being added after changing or disconnecting a device.
- Refactored ADB and analytics panel state management to improve consistency and reduce duplicated code.

### Fixed
- Removed deprecated `FileSaverDescriptor` constructor usage.

## [0.5.5]

### Fixed
- Fixed regression where active filters hid all analytics events.
- Fixed Excel export to only include columns for currently active parameter filters.
- Enhanced UI by disabling Save and Clear buttons when no ADB connection is present.

## [0.5.2]

### Fixed
- Fixed plugin crash in Android Studio Meerkat.

## [0.5.1]

### Added
- Export analytics events and properties to Excel file.
- Option to export only filtered events via a dialog.
- Integration with Apache POI for Excel generation.

### Changed
- Updated ToolWindow content initialization to receive the project instance.
- Added a Save button to the toolbar.
- Updated tooltips to use HTML chunks for better rendering.

## [0.4.4]

### Changed
- Changed buttons logic.

### Fixed
- Set plugin paused by default.

## [0.4.3]

### Added
- Add an "All" checkbox to select or deselect every parameter, with an indeterminate state for partial selections.
- Add a "Remove filters" link to clear text entered in parameter filters without changing their selection.

### Changed
- Keep filter input sizes and spacing stable when resizing the dialog.
- Extract parameter-matching logic into a separate, tested component.

### Fixed
- Hide analytics events when all parameters are deselected.
- Allow the "All" checkbox to be selected again after deselecting everything.

## [0.4.2]

### Fixed
- Compile Java and Kotlin bytecode for Java 17 so the plugin loads in Android Studio Meerkat with JDK 17.

## [0.4.1]

### Fixed
- Event-name search works independently of parameter filters, including while analytics collection is paused.

## [0.4.0]

### Added
- Parameter filters dialog with per-parameter visibility controls and optional value matching.
- Pause and resume controls for incoming analytics events; events received while paused appear on resume.

### Changed
- Events match the selected parameter filters when at least one selected parameter is present; all filled-in values must match.
- Applying parameter filters resyncs before filtering, and resync preserves filter settings.
- The Parameters tab displays only selected parameters when filters are selected.
- Parameter filters button appears disabled when no analytics events are available.

## [0.2.0]

### Changed
- Internal restructuring: the tool window was split into small components (`model`, `data`, `ui`) with no visual or behavioral changes.

## [0.1.1]

### Added
- ADB status indicator (green: device connected, red: no device / adb not available).
- Automatic resync when a device reconnects.

### Fixed
- Resync duplicated events; it now clears events and user properties and reloads them from logcat.

## [0.1.0]

### Added
- Always-active filter field below the toolbar (replaces the search button), with debounce.
- Icon-only Sync and Clear actions with hover feedback.
- Strings moved to `strings.xml`.

### Changed
- New button-style event list, folder-style Parameters/Properties tabs with fading side lines.
- Thinner, easier-to-grab resize divider.
- More spacing between parameter names and values.

### Fixed
- IDE freeze when clearing the filter with many accumulated events.

## [0.0.3]

### Added
- Search button to filter events by name.

### Fixed
- Clear no longer removes user properties.

## [0.0.2]

### Changed
- Long event titles are truncated with an ellipsis; full title shown in a tooltip.

## [0.0.1]

### Added
- Real-time list of Firebase Analytics events read from logcat through adb.
- Parameters and user properties views.
- Clear and Sync buttons.
