package app.scanteranga.mobile;

import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.util.Base64;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;
import androidx.activity.result.ActivityResult;
import java.io.OutputStream;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@CapacitorPlugin(name = "AndroidStorage")
public class AndroidStoragePlugin extends Plugin {
    private static final String PREFERENCES = "scanteranga-storage";
    private static final String TREE_URI_KEY = "directory-tree-uri";
    private final Map<String, OpenFile> openFiles = new ConcurrentHashMap<>();

    private static class OpenFile {
        private final Uri uri;
        private final OutputStream stream;

        private OpenFile(Uri uri, OutputStream stream) {
            this.uri = uri;
            this.stream = stream;
        }
    }

    @PluginMethod
    public void pickDirectory(PluginCall call) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        );
        startActivityForResult(call, intent, "onPickDirectoryResult");
    }

    @ActivityCallback
    private void onPickDirectoryResult(PluginCall call, ActivityResult result) {
        if (call == null) return;
        if (result.getResultCode() != android.app.Activity.RESULT_OK || result.getData() == null || result.getData().getData() == null) {
            call.reject("Directory selection canceled.");
            return;
        }

        Uri uri = result.getData().getData();
        int flags = result.getData().getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        try {
            getContext().getContentResolver().takePersistableUriPermission(uri, flags);
            getContext().getSharedPreferences(PREFERENCES, 0).edit().putString(TREE_URI_KEY, uri.toString()).apply();
            JSObject response = new JSObject();
            response.put("uri", uri.toString());
            response.put("name", GetDisplayName(uri));
            call.resolve(response);
        } catch (Exception error) {
            call.reject("Could not retain access to the selected directory.", error);
        }
    }

    @PluginMethod
    public void createFile(PluginCall call) {
        try {
            Uri treeUri = GetTreeUri(call);
            String relativePath = call.getString("path");
            if (relativePath == null || relativePath.trim().isEmpty()) {
                throw new IllegalArgumentException("A file path is required.");
            }

            String[] segments = relativePath.split("/");
            String fileName = ValidateSegment(segments[segments.length - 1]);
            String parentDocumentId = DocumentsContract.getTreeDocumentId(treeUri);
            for (int index = 0; index < segments.length - 1; index++) {
                parentDocumentId = GetOrCreateDirectory(treeUri, parentDocumentId, ValidateSegment(segments[index]));
            }

            Uri parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocumentId);
            Uri fileUri = FindChild(treeUri, parentDocumentId, fileName);
            if (fileUri != null) {
                DocumentsContract.deleteDocument(getContext().getContentResolver(), fileUri);
            }
            fileUri = DocumentsContract.createDocument(getContext().getContentResolver(), parentUri, "application/octet-stream", fileName);
            if (fileUri == null) throw new IllegalStateException("Android could not create the requested file.");

            OutputStream stream = getContext().getContentResolver().openOutputStream(fileUri, "wt");
            if (stream == null) throw new IllegalStateException("Android could not open the requested file.");
            String id = UUID.randomUUID().toString();
            openFiles.put(id, new OpenFile(fileUri, stream));
            JSObject response = new JSObject();
            response.put("id", id);
            call.resolve(response);
        } catch (Exception error) {
            call.reject("Could not create the file in the selected directory.", error);
        }
    }

    @PluginMethod
    public void writeFileChunk(PluginCall call) {
        try {
            String id = call.getString("id");
            String data = call.getString("data");
            if (id == null || data == null) throw new IllegalArgumentException("The stream id and file data are required.");
            OpenFile file = openFiles.get(id);
            if (file == null) throw new IllegalStateException("The output stream is not available.");
            file.stream.write(Base64.decode(data, Base64.DEFAULT));
            call.resolve();
        } catch (Exception error) {
            call.reject("Could not write the file data.", error);
        }
    }

    @PluginMethod
    public void closeFile(PluginCall call) {
        CloseOutput(call, false);
    }

    @PluginMethod
    public void abortFile(PluginCall call) {
        CloseOutput(call, true);
    }

    private void CloseOutput(PluginCall call, boolean abort) {
        String id = call.getString("id");
        if (id == null) {
            call.reject("The stream id is required.");
            return;
        }
        OpenFile file = openFiles.remove(id);
        if (file == null) {
            call.resolve();
            return;
        }
        try {
            file.stream.close();
            if (abort) DocumentsContract.deleteDocument(getContext().getContentResolver(), file.uri);
            call.resolve();
        } catch (Exception error) {
            call.reject(abort ? "Could not abort the file write." : "Could not finish writing the file.", error);
        }
    }

    private Uri GetTreeUri(PluginCall call) {
        String providedUri = call.getString("uri");
        if (providedUri == null) {
            providedUri = getContext().getSharedPreferences(PREFERENCES, 0).getString(TREE_URI_KEY, null);
        }
        if (providedUri == null) throw new IllegalStateException("Select a media directory first.");
        return Uri.parse(providedUri);
    }

    private String GetOrCreateDirectory(Uri treeUri, String parentDocumentId, String name) throws Exception {
        Uri existing = FindChild(treeUri, parentDocumentId, name);
        if (existing != null) return DocumentsContract.getDocumentId(existing);
        Uri parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocumentId);
        Uri created = DocumentsContract.createDocument(getContext().getContentResolver(), parentUri, DocumentsContract.Document.MIME_TYPE_DIR, name);
        if (created == null) throw new IllegalStateException("Android could not create a chapter directory.");
        return DocumentsContract.getDocumentId(created);
    }

    private Uri FindChild(Uri treeUri, String parentDocumentId, String name) {
        ContentResolver resolver = getContext().getContentResolver();
        Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocumentId);
        String[] projection = {
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME
        };
        try (Cursor cursor = resolver.query(childrenUri, projection, null, null, null)) {
            if (cursor == null) return null;
            int idColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID);
            int nameColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME);
            while (cursor.moveToNext()) {
                if (name.equals(cursor.getString(nameColumn))) {
                    return DocumentsContract.buildDocumentUriUsingTree(treeUri, cursor.getString(idColumn));
                }
            }
        }
        return null;
    }

    private String GetDisplayName(Uri treeUri) {
        String documentId = DocumentsContract.getTreeDocumentId(treeUri);
        Uri documentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId);
        try (Cursor cursor = getContext().getContentResolver().query(
            documentUri,
            new String[] { DocumentsContract.Document.COLUMN_DISPLAY_NAME },
            null,
            null,
            null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                if (name != null) return name;
            }
        }
        return "Android storage";
    }

    private String ValidateSegment(String segment) {
        String value = segment.trim();
        if (value.isEmpty() || value.equals(".") || value.equals("..") || value.contains("\\") || value.contains(":")) {
            throw new IllegalArgumentException("The file path contains an invalid component.");
        }
        return value;
    }
}
