# Oncall Refactor Design

Add `Oncall` as the parent aggregate for batch schedule creation. An Oncall stores the user's batch creation snapshot, and generated schedules become child rows linked by `oncallId`.

Creating an Oncall validates the same target and shift rules as the current schedule batch flow, persists the Oncall snapshot, expands it into child schedules, and writes those schedules with the new `oncallId`. Updating an Oncall replaces its generated schedules: delete schedules for the Oncall, update the snapshot, and regenerate schedules from the new snapshot.

Fixed shift generation treats an `endTime` of `00:00` after a non-midnight `startTime` as a next-day end timestamp, which represents user-facing `24:00`.

Legacy schedules where `oncallId IS NULL` are grouped into Oncalls by `groupId/groupCode OR productTree fields + businessType`. Each group creates one `legacyImported=true` Oncall and links its schedules to that Oncall. Legacy Oncalls keep a minimal snapshot because the original batch request cannot be fully reconstructed from generated schedules.

Schedule batch compatibility remains: `POST /schedules/batch` delegates to Oncall creation and returns the generated schedules.
