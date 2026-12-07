# Privacy

trAIng stores the food diary, profile, workouts, preferences, and saved API keys on
the device. API keys are stored with Android's encrypted preferences and are not
included in Google Drive backups.

## Optional connections

- When you use an AI provider, the prompt and any selected text, food photos, or audio
  are sent directly to the provider configured in the app, using your own API key.
  The provider's privacy policy and terms apply to that request. On-device models
  process supported requests locally.
- Scanning a barcode queries Open Food Facts. If you configure a USDA FoodData Central
  key and use that lookup, the barcode is sent to USDA.
- Health Connect data is accessed only after you grant its Android permissions.
- Google Drive backup is optional. When enabled, the app stores its backup in your
  Google Drive account; Google's terms and privacy policy apply.
- Downloading an on-device model contacts the model host to fetch the files you
  explicitly selected. Diary data is not part of that download.

This build does not use a trAIng-hosted AI proxy, subscriptions, analytics, ads, or
the previous project's hosted services. Data shared with third-party providers is
governed by those providers' policies.

Deleting data in the app clears the local copy. It does not delete a backup already
stored in Google Drive; remove that file from Drive separately.
