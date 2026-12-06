
ALTER TABLE account_overdrafts
ADD transaction_line_id varchar(255);

ALTER TABLE account_overdrafts
ADD CONSTRAINT fk_account_overdrafts_transaction_line_id
FOREIGN KEY (transaction_line_id)
REFERENCES transaction_lines(id);
