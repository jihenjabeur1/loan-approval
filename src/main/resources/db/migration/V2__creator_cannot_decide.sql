alter table loan
    add constraint loan_creator_cannot_decide
    check (decided_by <> created_by);