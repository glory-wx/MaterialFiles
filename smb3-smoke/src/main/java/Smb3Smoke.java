import com.hierynomus.msdtyp.AccessMask;
import com.hierynomus.msfscc.fileinformation.FileIdFullDirectoryInformation;
import com.hierynomus.mserref.NtStatus;
import com.hierynomus.mssmb2.SMB2CreateDisposition;
import com.hierynomus.mssmb2.SMB2ShareAccess;
import com.hierynomus.mssmb2.SMBApiException;
import com.hierynomus.smbj.SMBClient;
import com.hierynomus.smbj.SmbConfig;
import com.hierynomus.smbj.auth.AuthenticationContext;
import com.hierynomus.smbj.connection.Connection;
import com.hierynomus.smbj.session.Session;
import com.hierynomus.smbj.share.DiskShare;
import com.hierynomus.smbj.share.File;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumSet;

/** Functional interoperability test against an isolated Samba encryption-required share. */
public final class Smb3Smoke {
    public static void main(String[] args) throws Exception {
        AuthenticationContext auth = new AuthenticationContext(
            "smb3ci", "smb3-ci-only".toCharArray(), "");
        boolean rejected = false;
        try (SMBClient client = new SMBClient();
             Connection connection = client.connect("127.0.0.1", 1445)) {
            try (Session session = connection.authenticate(auth)) {
                session.connectShare("test").close();
            }
        } catch (SMBApiException expected) {
            if (expected.getStatus() != NtStatus.STATUS_ACCESS_DENIED) {
                throw expected;
            }
            rejected = true;
            System.out.println("PASS: upstream default client rejected with STATUS_ACCESS_DENIED");
        }
        if (!rejected) throw new AssertionError("Baseline unexpectedly accepted: test server is not enforcing encryption");

        try (SMBClient client = new SMBClient(SmbConfig.builder().withEncryptData(true).build());
             Connection connection = client.connect("127.0.0.1", 1445);
             Session session = connection.authenticate(auth);
             DiskShare share = (DiskShare) session.connectShare("test")) {
            byte[] expected = "material-files-smb3-smoke\n".getBytes(StandardCharsets.UTF_8);
            String name = "materialfiles-smoke.txt";
            try (File file = share.openFile(name,
                    EnumSet.of(AccessMask.GENERIC_READ, AccessMask.GENERIC_WRITE),
                    null, SMB2ShareAccess.ALL, SMB2CreateDisposition.FILE_OVERWRITE_IF, null)) {
                file.write(expected, 0);
                byte[] actual = new byte[expected.length];
                int length = file.read(actual, 0);
                if (length != expected.length || !Arrays.equals(expected, actual)) {
                    throw new AssertionError("Read/write mismatch");
                }
            }
            if (share.list("", FileIdFullDirectoryInformation.class).stream().noneMatch(entry -> name.equals(entry.getFileName()))) {
                throw new AssertionError("Directory listing did not contain test file");
            }
            share.rm(name);
            System.out.println("PASS: encrypted authentication, listing, upload, download and deletion");
        }
    }
}
