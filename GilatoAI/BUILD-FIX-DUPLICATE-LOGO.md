# Android duplicate logo resource fix

The supplied logo resource has been renamed to `gilatoai_brand_mark.webp` so it no longer collides with an older `gilatoai_logo.png` that may still exist in a GitHub repository after uploading files over an existing checkout.

If you prefer to keep the original resource name instead, delete the stale `android/app/src/main/res/drawable-nodpi-v4/gilatoai_logo.png` from the repository before building. Do not keep two Android drawable files with the same resource basename, even when their extensions or drawable qualifiers differ.
