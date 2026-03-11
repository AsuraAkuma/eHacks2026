package ehacks._6.server.lib;

import java.lang.reflect.Field;

public class AdminPermissions {
    public Boolean manageEventDetails = false;
    public Boolean manageEventSchedule = false;
    public Boolean manageSponsors = false;
    public Boolean manageFaqs = false;
    public AdminManageAdminPermissions manageAdmins = new AdminManageAdminPermissions();
    public AdminRegistrationPermissions manageRegistrations = new AdminRegistrationPermissions();
    public Boolean manageCheckIn = false;
    public Boolean viewAnalytics = false;
    public AdminJudgePermissions manageJudges = new AdminJudgePermissions();
    public Boolean manageShirts = false;
    public AdminEasterEggPermissions manageEasterEggs = new AdminEasterEggPermissions();

    public AdminPermissions combineRolePermissions(AdminPermissions rolePermissions) {
        // Get all keys in AdminPermissions
        Field[] fields = AdminPermissions.class.getDeclaredFields();
        AdminPermissions combined = new AdminPermissions();
        for (Field field : fields) {
            try {
                Object value = field.get(this);
                if (value instanceof Boolean) {
                    // If either is true, set to true
                    Boolean combinedValue = (Boolean) value || (Boolean) field.get(rolePermissions);
                    field.set(combined, combinedValue);
                } else {
                    // It's a nested permissions object
                    Object nestedValue = field.get(rolePermissions);
                    Object combinedNested = value.getClass().getDeclaredConstructor().newInstance();
                    Field[] nestedFields = value.getClass().getDeclaredFields();
                    for (Field nestedField : nestedFields) {
                        Boolean nestedFieldValue = (Boolean) nestedField.get(value)
                                || (Boolean) nestedField.get(nestedValue);
                        nestedField.set(combinedNested, nestedFieldValue);
                    }
                    field.set(combined, combinedNested);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return combined;
    }

    public Boolean getPermission(String permissionName) {
        try {
            return (Boolean) AdminPermissions.class.getField(permissionName).get(this);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
