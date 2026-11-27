package com.pccw.common.dto.email;

public class RecipientGroup {

  private String emailAddress;
  private RecipientGroupType emailType;

  public RecipientGroup(String emailtype, String emailaddress) {

    emailAddress = emailaddress;
    switch (emailtype) {
      case "S":
        emailType = RecipientGroupType.SUCCESS;
        break;
      case "F":
        emailType = RecipientGroupType.FAILED;
        break;
      case "R":
        emailType = RecipientGroupType.ERROR;
        break;
      default:
        emailType = RecipientGroupType.FAILED;

        break;
    }
  }

  public String getEmailAddress() {
    return emailAddress;
  }

  public void setEmailAddress(String emailAddress) {
    this.emailAddress = emailAddress;
  }

  public RecipientGroupType getEmailType() {
    return emailType;
  }

  public void setEmailType(RecipientGroupType emailType) {
    this.emailType = emailType;
  }

  @Override
  public String toString() {
    return this.emailAddress;
  }
}
