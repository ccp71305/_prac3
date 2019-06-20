package com.inttra.mercury.cam.excel.contract;

import com.inttra.atlantida.helper.ErrorString;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.excel.ExcelDataParseUtil;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRow;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static com.inttra.atlantida.helper.ErrorString.wrap;

public class CommitmentRecordParser {
    private static final String ACCOUNT_ALIASES_DELIMITER = "\\s*~\\s*";
    private static final int COMMITMENTS_STEP = 3;

    public List<CommitmentExcelRecord> parseCommitments(ExcelRow excelRow, int lastStaticHeaderColumnNumber, List<ErrorString> errors) {
        final int commitmentsStartIndex = lastStaticHeaderColumnNumber + 1;
        List<CommitmentExcelRecord> commitments = new ArrayList<>();
        for (int i = commitmentsStartIndex; i < excelRow.getCells().size(); i = i + COMMITMENTS_STEP) {
            String rateTypeRaw = excelRow.getColumnValue(i + CommitmentExcelRecord.Column.RATE_TYPE);
            String mqcRaw = excelRow.getColumnValue(i + CommitmentExcelRecord.Column.MQC);
            String accountAliases = excelRow.getColumnValue(i + CommitmentExcelRecord.Column.ACCOUNT_ALIASES);

            if (Stream.of(rateTypeRaw, mqcRaw, accountAliases).anyMatch(StringUtils::isNotBlank)) {
                CommitmentExcelRecord commitment = parseCommitment(rateTypeRaw, mqcRaw, accountAliases, errors);
                commitments.add(commitment);
            }
        }
        if (commitments.isEmpty()) errors.add(wrap(ExcelErrorMessages.NO_TERMS));
        return commitments;
    }

    private CommitmentExcelRecord parseCommitment(String rateTypeRaw, String mqcRaw, String accountAliasesRaw, List<ErrorString> errors) {
        CommitmentExcelRecord term = new CommitmentExcelRecord();

        Optional<RateType> rateType = ExcelDataParseUtil.getRateType(rateTypeRaw);
        if (!rateType.isPresent()) {
            errors.add(wrap(ExcelErrorMessages.RATE_TYPE_INVALID));
        }
        rateType.ifPresent(term::setRateType);

        Optional<Integer> mqc = ExcelDataParseUtil.getMqc(mqcRaw, errors);
        mqc.ifPresent(term::setMqc);

        term.setAccountAliases(parseAliases(accountAliasesRaw));
        if (term.getAccountAliases().isEmpty() && rateType.orElse(RateType.FAK) == RateType.NAC) {
            errors.add(wrap(ExcelErrorMessages.NO_ACCOUNT_ALIAS));
        }

        return term;
    }

    private List<String> parseAliases(String accountAliasesRaw) {
        List<String> accountAliases = new ArrayList<>();
        if (StringUtils.isNotBlank(accountAliasesRaw)) {
            accountAliases.addAll(Arrays.asList(accountAliasesRaw.trim().split(ACCOUNT_ALIASES_DELIMITER)));
        }
        return accountAliases;
    }
}
