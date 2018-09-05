package com.inttra.mercury.cfast.updatetrigger.handler.model;

import com.amazonaws.services.dynamodbv2.document.Item;

public class ModifiedItem {
        private final Item oldItem;
        private final Item newItem;

        public ModifiedItem(Item oldItem, Item newItem) {
            this.oldItem = oldItem;
            this.newItem = newItem;
        }

        public Item getOldItem() {
            return oldItem;
        }

        public Item getNewItem() {
            return newItem;
        }
    }