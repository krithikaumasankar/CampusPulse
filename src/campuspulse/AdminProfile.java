package campuspulse;

import java.awt.BorderLayout;

/*
 * AdminProfile
 * ------------
 * My Profile page of the admin: AdminPage (sidebar + top bar)
 * with the shared ProfilePanel inside.
 */
public class AdminProfile extends AdminPage {

    public AdminProfile(String username, int adminId) {
        super(username, adminId, "My Profile", "\u263A", "My Profile");

        contentHolder.add(new ProfilePanel(this, adminId), BorderLayout.CENTER);

        setVisible(true);
    }

    @Override
    protected void loadData() {
        // nothing to do: ProfilePanel loads its own data
    }
}