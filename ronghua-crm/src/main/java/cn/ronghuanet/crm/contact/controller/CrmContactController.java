package cn.ronghuanet.crm.contact.controller;

import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import cn.ronghuanet.crm.contact.domain.CrmContact;
import cn.ronghuanet.crm.contact.query.CrmContactQuery;
import cn.ronghuanet.crm.contact.service.CrmContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "CRM-联系人")
@RestController
@RequestMapping("/crm/api/contact")
@RequiredArgsConstructor
public class CrmContactController {

    private final CrmContactService contactService;

    @Operation(summary = "联系人分页")
    @RequiresPermission("crm:contact:list")
    @GetMapping("/page")
    public R<PageResult<CrmContact>> page(CrmContactQuery query) {
        return R.ok(contactService.page(query));
    }

    @Operation(summary = "联系人详情")
    @RequiresPermission("crm:contact:list")
    @GetMapping("/{id}")
    public R<CrmContact> get(@PathVariable Long id) {
        return R.ok(contactService.get(id));
    }

    @Operation(summary = "新增联系人")
    @RequiresPermission("crm:contact:create")
    @PostMapping
    public R<Long> create(@RequestBody CrmContact contact) {
        return R.ok(contactService.create(contact));
    }

    @Operation(summary = "修改联系人")
    @RequiresPermission("crm:contact:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody CrmContact contact) {
        contactService.update(id, contact);
        return R.ok();
    }

    @Operation(summary = "删除联系人")
    @RequiresPermission("crm:contact:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        contactService.delete(id);
        return R.ok();
    }
}
